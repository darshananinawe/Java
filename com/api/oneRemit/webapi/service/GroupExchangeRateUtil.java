package com.api.oneRemit.webapi.service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import com.api.oneRemit.webapi.entity.RateRequestDTO;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.PromoCodeController;
import com.api.remitGuru.web.controller.SQLRepositoryController;

public class GroupExchangeRateUtil {
	public SQLRepositoryController repository;

	public GroupExchangeRateUtil() {
		this.repository = new SQLRepositoryController();
	}

	public RateRequestDTO computeExRate(String groupId) {

		String sendModeCodeRSS = "CIP";
		String programCodeRSS = "FER";
		
		if (groupId.equals("ICA"))
			sendModeCodeRSS = "ACH";
		
		if (groupId.equals("IUK"))
			programCodeRSS = "FEROB"; //changed from FEROB open banking s requirement 
		
		if (groupId.equals("IUS"))
			programCodeRSS = "NLIFER";

		if(groupId.equals("IUS"))
		{
			ArrayList<String[]> resultExchangeRate = getGroupActiveRateSlabDetailsProgram(groupId, sendModeCodeRSS, programCodeRSS);// groupCurrRateCntrl

			return createJSONSimpleSlab(resultExchangeRate, groupId);
		}
		else
		{
			ArrayList<String[]> resultExchangeRate = getExchangeRate(groupId, sendModeCodeRSS, programCodeRSS);// groupCurrRateCntrl
			return createJSON(resultExchangeRate, groupId);
		}
	
		// FER
		/*ArrayList<String[]> resultExchangeRateFixed = getExchangeRate(groupId, sendModeCodeRSS, "NORMAL");// groupCurrRateCntrl

		Logger.log("Fixed Rate Array", "groupCurrencyModifyCheckerAction.jsp", "groupCurrencyModifyCheckerAction", null,
				Logger.INFO);

		if (resultExchangeRateFixed != null && resultExchangeRateFixed.size() > 0) {
			for (int i = 0; i < resultExchangeRateFixed.size(); i++) {
				resultExchangeRate.add(resultExchangeRateFixed.get(i));
			}
		}*/
	}

	private RateRequestDTO createJSON(ArrayList<String[]> exchangeRateList, String groupId) {
		
		GroupController grpCntrl 	= new GroupController();
		ArrayList groupServiceData = new ArrayList<>();
		try
		{
			groupServiceData = grpCntrl.getGroupServiceList(groupId);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getGroupServiceList()  ", "GroupExchangeRateUtil.java","GroupExchangeRateUtil", t, Logger.CRITICAL);
		}
		
		int exchnageRateDecimals = 2, destAmtDecimals = 0, sendAmtRoundingOption = 0, sendAmtDecimals = 0,roundingOption = 0,ferExpiryDays = 0,exRateRoundingOption = 0;
		String liveRate = "N",limitWithFee = "N"; 
		
		if(groupServiceData != null && groupServiceData.size() > 0)
		{
			String[] temp = (String[])groupServiceData.get(0);
			
			exchnageRateDecimals = Integer.parseInt(temp[26] == null ? "2" : temp[26]);
			destAmtDecimals		 = Integer.parseInt(temp[27] == null ? "0" : temp[27]);
			sendAmtRoundingOption= Integer.parseInt(temp[28] == null ? "0" : temp[28]);
			sendAmtDecimals		 = Integer.parseInt(temp[29] == null ? "0" : temp[29]);
			roundingOption  	 = Integer.parseInt(temp[8] == null ? "0" : temp[8]);
			liveRate			 = temp[17] == null ? "N" : temp[17];
			ferExpiryDays  		 = Integer.parseInt(temp[6] == null ? "0" : temp[6]);
			exRateRoundingOption= Integer.parseInt(temp[38] == null ? "0" : temp[38]);
			limitWithFee		 = (temp[40] == null ? "N" : temp[40]);
		}
		RateRequestDTO rateObj = new RateRequestDTO();

		ArrayList<String[]> slabList = new ArrayList<>();

		try {
			slabList = getGroupActiveSlabDetails(groupId);
		} catch (Throwable t) {
			Logger.log("ERROR IN getGroupActiveSlabDetails", "GroupExchangeRateUtil.java",
					"GroupExchangeRateUtil", t, Logger.CRITICAL);
		}
		
		String promoFlatPerFlag = "",promoValue = "",promoType = "";
		ArrayList result= new ArrayList<>();
		
		try {
			PromoCodeController prmCntrl = new PromoCodeController();
			
			String recvBankPromo = EnvProperties.getPropertyValue("SAME_BANK_PROMO") == null ? "" : EnvProperties.getPropertyValue("SAME_BANK_PROMO");
			
			ArrayList data= new ArrayList<>();
			
			data.add(groupId);
			data.add(recvBankPromo);
		
			result = prmCntrl.getPromoDetails(data);
			
		} catch (Throwable t) {
			Logger.log("ERROR IN getPromoDetails", "GroupExchangeRateUtil.java",
					"GroupExchangeRateUtil", t, Logger.CRITICAL);
		}
		
		if(null != result && result.size() > 0)
		{
			String temp[] = (String[])result.get(0);
			
			promoType = temp[4] == null ? "" : temp[4];
			promoFlatPerFlag = temp[6] == null ? "" : temp[6];
			promoValue = temp[5] == null ? "" : temp[5];
		}

		try {
			DecimalFormat df = new DecimalFormat("0.00");
			
			for (int i = 0; i < exchangeRateList.size(); i++) {
				String temp[] = exchangeRateList.get(i);
				boolean corridorActive = false;
				
				String conversionRate = temp[4];
				String totalSpread = temp[5];
				
				if(null != temp[12])
				{
					/*if(Double.parseDouble(temp[12]) > Double.parseDouble(temp[4]))
						conversionRate		= temp[4];
					else
						conversionRate		= temp[12];*/
					conversionRate = setMinConversionRate(temp, exchnageRateDecimals);
					
					BigDecimal conversionRateTemp = new BigDecimal(conversionRate);//.setScale(exchnageRateDecimals, exRateRoundingOption);
					
					conversionRate = ""+ conversionRateTemp;
				}
				else
				{
					conversionRate		= temp[4];
				}
				
				Logger.log("conversionRate after setMinConversionRate :"+conversionRate, "GroupExchangeRateUtil.java",
						"GroupExchangeRateUtil", null, Logger.DEBUG);

				// conversionRate = String.valueOf(Double.parseDouble(conversionRate) -
				// (Double.parseDouble(conversionRate) * Double.parseDouble(totalSpread)));

				DecimalFormat dfExRate = new DecimalFormat("#.00###");

				if (temp[9].equalsIgnoreCase("N")) {
					if (temp[8].equalsIgnoreCase("F")) {
						conversionRate = dfExRate
								.format(Double.parseDouble("" + conversionRate) - Double.parseDouble("" + totalSpread));
					} else {
						conversionRate = String.valueOf(Double.parseDouble("" + conversionRate)
								- (Double.parseDouble("" + conversionRate) * Double.parseDouble("" + totalSpread)));
					}
				} else {
					if (temp[8].equalsIgnoreCase("F")) {
						conversionRate = dfExRate
								.format(Double.parseDouble("" + conversionRate) + Double.parseDouble("" + totalSpread));
					} else {
						conversionRate = String.valueOf(Double.parseDouble("" + conversionRate)
								+ (Double.parseDouble("" + conversionRate) * Double.parseDouble("" + totalSpread)));
					}
				}
				
				if("EP".equalsIgnoreCase(promoType))
				{	
					if("F".equalsIgnoreCase(promoFlatPerFlag))
					{
						if(null != promoValue)
						{	
							conversionRate = dfExRate.format((Double.parseDouble( ""+conversionRate) * 100) + (Double.parseDouble("" +promoValue) * 100));
							
							conversionRate = dfExRate.format(Double.parseDouble(conversionRate) / 100);
						}
					}
					else // for P - percentage 
					{
						if(null != promoValue)
						{	
							conversionRate = String.valueOf(Double.parseDouble( ""+ conversionRate) * (1 + Double.parseDouble(promoValue)));							
						}
					}
				}

				/*if (conversionRate.substring(conversionRate.indexOf('.') + 1, conversionRate.length()).length() > 2) {
					conversionRate = conversionRate.substring(0, conversionRate.indexOf('.') + 3);
				}*/
				
				Logger.log("conversionRate after setMinConversionRate 2:"+conversionRate, "GroupExchangeRateUtil.java",
						"GroupExchangeRateUtil", null, Logger.DEBUG);
				
				BigDecimal netConversionRate = new BigDecimal(conversionRate).setScale(exchnageRateDecimals, exRateRoundingOption);
				
				Logger.log("netConversionRate:"+netConversionRate, "GroupExchangeRateUtil.java",
						"GroupExchangeRateUtil", null, Logger.DEBUG);
				
				rateObj.setSendCurrency(temp[1]);
				rateObj.setRecvCurrency(temp[3]);
				rateObj.setProgram(temp[7]);
				
				
				String timeZoneFrom = null, timeZoneTo = null;
				String timeZoneMode = null;
				if("IUK".equals(groupId))
				{
					timeZoneTo = "GMT Standard Time";  //"+00:00";  //"+1:00";
					timeZoneFrom = "India Standard Time";
					timeZoneMode = "GMT";
				}
				else if("ICA".equals(groupId))
				{
					timeZoneTo = "Canada Central Standard Time";  //"-06:00";
					timeZoneFrom = "India Standard Time";
					timeZoneMode = "CST";
				}
				else
				{
					timeZoneTo = "GMT Standard Time";
					timeZoneFrom = "India Standard Time";
					timeZoneMode = "GMT";
				}
				
				RGUtil rgUtil = new RGUtil();
				
				try
				{
					//SimpleDateFormat formatter1 = new SimpleDateFormat("E, MMM dd, yyyy HH:mm:ss z");  
					
					//SimpleDateFormat formatter2 = new SimpleDateFormat("dd MMM yyyy HH:mm:ss");  
					String pubDate = RGUtil.getFomattedDate("dd/MM/yyyy, HH:mm:ss a", new Date());// Changed to current date
					
					//String pubDate = RGUtil.getFomattedDate("E, MMM dd, yyyy HH:mm:ss z", new Date());
					
					//String pubDateTz = rgUtil.calculateTimeZone(pubData,"E, MMM dd, yyyy HH:mm:ss z","+05:30",timeZone,groupId);
					String pubDateTz = rgUtil.getTimeZoneWiseTime(timeZoneFrom, timeZoneTo, RGUtil.getFomattedDate("yyyy-MM-dd HH:mm:ss a", new Date()), groupId);
					
					//Logger.log(" 1 pubDate : " + pubDate + ": pubDateTz : " + pubDateTz,"GroupExchangeRateUtil.java", "GroupExchangeRateUtil", null, Logger.INFO);
					
					pubDate = RGUtil.getStringFomattedDate("E, MMM dd, yyyy HH:mm:ss z", pubDate);
					pubDateTz = RGUtil.getStringFomattedDate("E, MMM dd, yyyy HH:mm:ss z", pubDateTz);
					
					//Logger.log(" 2 pubDate : " + pubDate + ": pubDateTz : " + pubDateTz,"GroupExchangeRateUtil.java", "GroupExchangeRateUtil", null, Logger.INFO);
							
					
					if("+01:00".equals(pubDateTz.split(" ")[2]))
						timeZoneMode = "BST";
					
					//formatter2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");  
					
					//pubDateTz = formatter1.format(formatter2.parse(pubDateTz));
					
					rateObj.setPubDate(pubDate);
					rateObj.setPubDateTZ(pubDateTz.replaceAll("IST",timeZoneMode));
				}
				catch (Throwable t) {
					Logger.log("Error in SimpleDateFormat", "GroupExchangeRateUtil.java", "GroupExchangeRateUtil", t,Logger.CRITICAL);
				}
				
				rateObj.setRate("1 " + temp[1] + " = " + netConversionRate + " " + temp[3]);

				/*if(null != temp[12])
				{
					if(Double.parseDouble(temp[12]) > Double.parseDouble(temp[4]))
						conversionRate		= temp[4];
					else
						conversionRate		= temp[12];
					conversionRate = setMinConversionRate(temp, exchnageRateDecimals);
				}
				else
				{
					conversionRate		= temp[4];
				}*/

				ArrayList<Map<String, String>> list = new ArrayList<>();

				for (int j = 0; j < slabList.size(); j++) {
					
					if(null != temp[12])
					{
						/*if(Double.parseDouble(temp[12]) > Double.parseDouble(temp[4]))
							conversionRate		= temp[4];
						else
							conversionRate		= temp[12];*/
						conversionRate = setMinConversionRate(temp, exchnageRateDecimals);
						
						BigDecimal conversionRateTemp = new BigDecimal(conversionRate);//.setScale(exchnageRateDecimals, exRateRoundingOption);
						
						conversionRate = ""+ conversionRateTemp;
					}
					else
					{
						conversionRate		= temp[4];
					}
					
					String[] tempSlab = (String[]) slabList.get(j);

					if (((temp[0].equals(tempSlab[2]) && temp[1].equals(tempSlab[3]) && temp[2].equals(tempSlab[4])
							&& temp[3].equals(tempSlab[5])
							&& (tempSlab[6].equalsIgnoreCase("CIP") || tempSlab[6].equalsIgnoreCase("PAD")
									|| tempSlab[6].equalsIgnoreCase("ACH"))
							&& (tempSlab[7].equalsIgnoreCase("NORMAL") || tempSlab[7].startsWith("FER") || tempSlab[7].startsWith("FERINST") || tempSlab[7].startsWith("NLIFER")
									|| tempSlab[7].equalsIgnoreCase("FIXF"))
							&& temp[7].equals(tempSlab[7])))
							|| ((temp[0].equals("GB") && groupId.equals("RXM") && temp[0].equals(tempSlab[2])
									&& temp[1].equals(tempSlab[3]) && temp[2].equals(tempSlab[4])
									&& temp[3].equals(tempSlab[5]) && (tempSlab[6].equalsIgnoreCase("WIRE"))
									&& (tempSlab[7].equalsIgnoreCase("NORMAL")) && temp[7].equals(tempSlab[7])))) {
						
						Logger.log("inside temp[0] : " + temp[0] + "  tempSlab[2] : " + tempSlab[2] + " temp[1] : "
										+ temp[1] + " tempSlab[3] : " + tempSlab[3] + " temp[2] : " + temp[2]
										+ " tempSlab[4] : " + tempSlab[4] + " temp[3] : " + tempSlab[5]
										+ " tempSlab[6] : " + tempSlab[6] + " tempSlab[7] : " + tempSlab[7],
								"GroupExchangeRateUtil.java", "GroupExchangeRateUtil", null, Logger.DEBUG);

						if (temp[1].equals("CAD") && tempSlab[6].equals("CIP"))
							continue;
						else if (temp[1].equals("USD") && tempSlab[7].equals("NORMAL"))
							continue;

						//conversionRate = tempSlab[11];
						totalSpread = tempSlab[16];
						String flatPercFlag = tempSlab[17] == null ? "" : tempSlab[17];

						// conversionRate = String.valueOf(Double.parseDouble(conversionRate) -
						// (Double.parseDouble(conversionRate) * Double.parseDouble(totalSpread)));

						if (temp[9].equalsIgnoreCase("N")) {
							if (flatPercFlag.equalsIgnoreCase("F")) {
								conversionRate = dfExRate.format(
										Double.parseDouble("" + conversionRate) - Double.parseDouble("" + totalSpread));
							} else {
								conversionRate = String.valueOf(Double.parseDouble("" + conversionRate)
										- (Double.parseDouble("" + conversionRate)
												* Double.parseDouble("" + totalSpread)));
							}
						} else {
							if (flatPercFlag.equalsIgnoreCase("F")) {
								conversionRate = dfExRate.format(
										Double.parseDouble("" + conversionRate) + Double.parseDouble("" + totalSpread));
							} else {
								conversionRate = String.valueOf(Double.parseDouble("" + conversionRate)
										+ (Double.parseDouble("" + conversionRate)
												* Double.parseDouble("" + totalSpread)));
							}
						}
						
						if("EP".equalsIgnoreCase(promoType))
						{	
							if("F".equalsIgnoreCase(promoFlatPerFlag))
							{
								if(null != promoValue)
								{	
									conversionRate = dfExRate.format((Double.parseDouble( ""+conversionRate) * 100) + (Double.parseDouble("" +promoValue) * 100));
									
									conversionRate = dfExRate.format(Double.parseDouble(conversionRate) / 100);
								}
							}
							else // for P - percentage 
							{
								if(null != promoValue)
								{	
									conversionRate = String.valueOf(Double.parseDouble( ""+ conversionRate) * (1 + Double.parseDouble(promoValue)));							
								}
							}
						}

						/*if (conversionRate.substring(conversionRate.indexOf('.') + 1, conversionRate.length()).length() > 2) {
							conversionRate = conversionRate.substring(0, conversionRate.indexOf('.') + 3);
						}*/
						
						netConversionRate = new BigDecimal(conversionRate).setScale(exchnageRateDecimals, exRateRoundingOption);
						
						Logger.log("netConversionRate:"+netConversionRate, "GroupExchangeRateUtil.java",
								"GroupExchangeRateUtil", null, Logger.DEBUG);
						
						corridorActive = true;
						DecimalFormat dformat = new DecimalFormat("0.00####");
						
						Map<String, String> details = new HashMap<>();
						details.put("rangeFrom", dformat.format(Double.parseDouble(""+tempSlab[9])));
						details.put("rangeTo", dformat.format(Double.parseDouble(""+tempSlab[10])));
						details.put("exchangerate", "" + netConversionRate);

						list.add(details);
					} else {
						Logger.log("*******************************inside temp[0] : " + temp[0] + "  tempSlab[2] : "
								+ tempSlab[2] + " temp[1] : " + temp[1] + " tempSlab[3] : " + tempSlab[3]
								+ " temp[2] : " + temp[2] + " tempSlab[4] : " + tempSlab[4] + " temp[3] : "
								+ tempSlab[5] + " tempSlab[6] : " + tempSlab[6] + " tempSlab[7] : " + tempSlab[7],
								"GroupExchangeRateUtil.java", "GroupExchangeRateUtil", null, Logger.DEBUG);
					}
				}

				if (corridorActive) {
					rateObj.setDetails(list);
					rateObj.setMessage("success");
				}
			}

		} catch (Throwable t) {
			Logger.log("ERROR IN getGroupActiveSlabDetails", "GroupExchangeRateUtil.java",
					"GroupExchangeRateUtil", t, Logger.CRITICAL);
		}
		return rateObj;

	}
	
	
	private RateRequestDTO createJSONSimpleSlab(ArrayList<String[]> exchangeRateList, String groupId) {
		
		GroupController grpCntrl 	= new GroupController();
		ArrayList groupServiceData = new ArrayList<>();
		try
		{
			groupServiceData = grpCntrl.getGroupServiceList(groupId);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getGroupServiceList()  ", "GroupExchangeRateUtil.java","GroupExchangeRateUtil", t, Logger.CRITICAL);
		}
		
		int exchnageRateDecimals = 2, destAmtDecimals = 0, sendAmtRoundingOption = 0, sendAmtDecimals = 0,roundingOption = 0,ferExpiryDays = 0,exRateRoundingOption = 0;
		String liveRate = "N",limitWithFee = "N"; 
		
		if(groupServiceData != null && groupServiceData.size() > 0)
		{
			String[] temp = (String[])groupServiceData.get(0);
			
			exchnageRateDecimals = Integer.parseInt(temp[26] == null ? "2" : temp[26]);
			destAmtDecimals		 = Integer.parseInt(temp[27] == null ? "0" : temp[27]);
			sendAmtRoundingOption= Integer.parseInt(temp[28] == null ? "0" : temp[28]);
			sendAmtDecimals		 = Integer.parseInt(temp[29] == null ? "0" : temp[29]);
			roundingOption  	 = Integer.parseInt(temp[8] == null ? "0" : temp[8]);
			liveRate			 = temp[17] == null ? "N" : temp[17];
			ferExpiryDays  		 = Integer.parseInt(temp[6] == null ? "0" : temp[6]);
			exRateRoundingOption= Integer.parseInt(temp[38] == null ? "0" : temp[38]);
			limitWithFee		 = (temp[40] == null ? "N" : temp[40]);
		}
		RateRequestDTO rateObj = new RateRequestDTO();

		ArrayList<Map<String, String>> list = new ArrayList<>();
		
		String promoFlatPerFlag = "",promoValue = "",promoType = "";
		ArrayList result= new ArrayList<>();
		
		try {
			PromoCodeController prmCntrl = new PromoCodeController();
			
			String recvBankPromo = EnvProperties.getPropertyValue("SAME_BANK_PROMO") == null ? "" : EnvProperties.getPropertyValue("SAME_BANK_PROMO");
			
			ArrayList data= new ArrayList<>();
			
			data.add(groupId);
			data.add(recvBankPromo);
		
			result = prmCntrl.getPromoDetails(data);
			
		} catch (Throwable t) {
			Logger.log("ERROR IN getPromoDetails", "GroupExchangeRateUtil.java",
					"GroupExchangeRateUtil", t, Logger.CRITICAL);
		}
		
		if(null != result && result.size() > 0)
		{
			String temp[] = (String[])result.get(0);
			
			promoType = temp[4] == null ? "" : temp[4];
			promoFlatPerFlag = temp[6] == null ? "" : temp[6];
			promoValue = temp[5] == null ? "" : temp[5];
		}

		try {
			DecimalFormat df = new DecimalFormat("0.00");
			
			for (int i = 0; i < exchangeRateList.size(); i++) {
				String temp[] = exchangeRateList.get(i);
				
				String conversionRate = temp[11];
				String totalSpread = temp[16];
			
				Logger.log("conversionRate after setMinConversionRate :"+conversionRate, "GroupExchangeRateUtil.java",
						"GroupExchangeRateUtil", null, Logger.DEBUG);

				DecimalFormat dfExRate = new DecimalFormat("#.00###");

				if (temp[20].equalsIgnoreCase("N")) {
					if (temp[17].equalsIgnoreCase("F")) {
						conversionRate = dfExRate
								.format(Double.parseDouble("" + conversionRate) - Double.parseDouble("" + totalSpread));
					} else {
						conversionRate = String.valueOf(Double.parseDouble("" + conversionRate)
								- (Double.parseDouble("" + conversionRate) * Double.parseDouble("" + totalSpread)));
					}
				} else {
					if (temp[17].equalsIgnoreCase("F")) {
						conversionRate = dfExRate
								.format(Double.parseDouble("" + conversionRate) + Double.parseDouble("" + totalSpread));
					} else {
						conversionRate = String.valueOf(Double.parseDouble("" + conversionRate)
								+ (Double.parseDouble("" + conversionRate) * Double.parseDouble("" + totalSpread)));
					}
				}
				
				if("EP".equalsIgnoreCase(promoType))
				{	
					if("F".equalsIgnoreCase(promoFlatPerFlag))
					{
						if(null != promoValue)
						{	
							conversionRate = dfExRate.format((Double.parseDouble( ""+conversionRate) * 100) + (Double.parseDouble("" +promoValue) * 100));
							
							conversionRate = dfExRate.format(Double.parseDouble(conversionRate) / 100);
						}
					}
					else // for P - percentage 
					{
						if(null != promoValue)
						{	
							conversionRate = String.valueOf(Double.parseDouble( ""+ conversionRate) * (1 + Double.parseDouble(promoValue)));							
						}
					}
				}

				/*if (conversionRate.substring(conversionRate.indexOf('.') + 1, conversionRate.length()).length() > 2) {
					conversionRate = conversionRate.substring(0, conversionRate.indexOf('.') + 3);
				}*/
				
				Logger.log("conversionRate after setMinConversionRate 2:"+conversionRate, "GroupExchangeRateUtil.java",
						"GroupExchangeRateUtil", null, Logger.DEBUG);
				
				BigDecimal netConversionRate = new BigDecimal(conversionRate).setScale(exchnageRateDecimals, exRateRoundingOption);
				
				Logger.log("netConversionRate:"+netConversionRate, "GroupExchangeRateUtil.java",
						"GroupExchangeRateUtil", null, Logger.DEBUG);
				
				rateObj.setSendCurrency(temp[3]);
				rateObj.setRecvCurrency(temp[5]);
				rateObj.setProgram(temp[7]);
				
				String timeZoneFrom = null, timeZoneTo = null;
				String timeZoneMode = null;
				
				timeZoneTo = "GMT Standard Time";
				timeZoneFrom = "India Standard Time";
				timeZoneMode = "GMT";
				
				RGUtil rgUtil = new RGUtil();
				
				try
				{
					//SimpleDateFormat formatter1 = new SimpleDateFormat("E, MMM dd, yyyy HH:mm:ss z");  
					
					//SimpleDateFormat formatter2 = new SimpleDateFormat("dd MMM yyyy HH:mm:ss");  
					String pubDate = RGUtil.getFomattedDate("dd/MM/yyyy, HH:mm:ss a", new Date());// Changed to current date
					
					//String pubDate = RGUtil.getFomattedDate("E, MMM dd, yyyy HH:mm:ss z", new Date());
					
					//String pubDateTz = rgUtil.calculateTimeZone(pubData,"E, MMM dd, yyyy HH:mm:ss z","+05:30",timeZone,groupId);
					String pubDateTz = rgUtil.getTimeZoneWiseTime(timeZoneFrom, timeZoneTo, RGUtil.getFomattedDate("yyyy-MM-dd HH:mm:ss a", new Date()), groupId);
					
					//Logger.log(" 1 pubDate : " + pubDate + ": pubDateTz : " + pubDateTz,"GroupExchangeRateUtil.java", "GroupExchangeRateUtil", null, Logger.INFO);
					
					pubDate = RGUtil.getStringFomattedDate("E, MMM dd, yyyy HH:mm:ss z", pubDate);
					pubDateTz = RGUtil.getStringFomattedDate("E, MMM dd, yyyy HH:mm:ss z", pubDateTz);
					
					//Logger.log(" 2 pubDate : " + pubDate + ": pubDateTz : " + pubDateTz,"GroupExchangeRateUtil.java", "GroupExchangeRateUtil", null, Logger.INFO);
							
					
					if("+01:00".equals(pubDateTz.split(" ")[2]))
						timeZoneMode = "BST";
					
					//formatter2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");  
					
					//pubDateTz = formatter1.format(formatter2.parse(pubDateTz));
					
					rateObj.setPubDate(pubDate);
					rateObj.setPubDateTZ(pubDateTz.replaceAll("IST",timeZoneMode));
					
					Logger.log("netConversionRate:"+netConversionRate, "GroupExchangeRateUtil.java",
							"GroupExchangeRateUtil", null, Logger.DEBUG);
					
					DecimalFormat dformat = new DecimalFormat("0.00####");
					
					Map<String, String> details = new HashMap<>();
					details.put("rangeFrom", dformat.format(Double.parseDouble(""+temp[9])));
					details.put("rangeTo", dformat.format(Double.parseDouble(""+temp[10])));
					details.put("exchangerate", "" + netConversionRate);
					list.add(details);
				}
				catch (Throwable t) {
					Logger.log("Error in SimpleDateFormat", "GroupExchangeRateUtil.java", "GroupExchangeRateUtil", t,Logger.CRITICAL);
				}
			}

			rateObj.setDetails(list);
			rateObj.setMessage("success");

		} catch (Throwable t) {
			Logger.log("ERROR IN getGroupActiveSlabDetails", "GroupExchangeRateUtil.java",
					"GroupExchangeRateUtil", t, Logger.CRITICAL);
		}
		return rateObj;

	}

	private ArrayList<String[]> getGroupActiveSlabDetails(String groupId) {
		StringBuffer query = new StringBuffer();
		ArrayList<String[]> result = new ArrayList<>();
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();

		query.append(" SELECT							");
		query.append("		a.currRateId,				");
		query.append("		a.groupId,					");
		query.append("		a.sendCountryCode,			");
		query.append("		a.sendCurrencyCode,			");
		query.append("		a.recvCountryCode,			");
		query.append("		a.recvCurrencyCode,			");
		query.append("		a.sendModeCode,				");
		query.append("		a.programCode,				");
		query.append("		a.roleId,					");
		query.append("		a.rangeFrom,				");
		query.append("		a.rangeTo,					");
		query.append("		a.conversionRate,			");
		query.append("		a.groupTxnSpread,			");
		query.append("		a.isGroupSpreadApplicable,	");
		query.append("		a.rgTxnSpread,				");
		query.append("		a.isRGSpreadApplicable,		");
		query.append("		a.totalSpread,				");
		query.append("		a.flatPercFlag,				");
		query.append("		b.roleName,					");
		query.append("		b.roleType,					");
		query.append("		a.outwardFlag,				");
		query.append("		d.country,					");
		query.append("		a.txnSpread1,				");
		query.append("		a.txnSpread2				");
		query.append(" FROM								");
		query.append("		GroupCurrencyRate a,		");
		query.append("		role_mst b,					");
		query.append("		GroupCountryCurrency c,		");
		query.append("		Country d,					");
		query.append("		GrpCntCurSendModeProgram e	");
		query.append(" WHERE							");
		query.append("		a.roleId = b.roleId			");
		query.append(" AND	a.sendCountryCode = c.countryCode	");
		query.append(" AND	a.sendCountryCode = d.countryCode	");
		query.append(" AND	a.groupId = c.groupId 		");

		query.append(" AND a.sendCountryCode = e.countryCode 	");
		query.append(" AND a.groupId  = e.groupId				");
		query.append(" AND a.sendCurrencyCode = e.currencyCode	");
		query.append(" AND a.sendModeCode = e.sendModeCode		");
		query.append(" AND a.programCode = e.programCode		");
		query.append(" AND e.isActive = 'Y'						");

		query.append(" AND  c.isActive = 'Y'			");
		query.append(" AND	a.isActive = 'Y'			");
		query.append(" AND	d.isActive = 'Y'			");
		query.append(" AND	a.groupId  = ?				");
		query.append(" AND	a.recordStatus = 'A'		");
		query.append(" ORDER BY d.displayOrder, a.sendCountryCode, a.sendCurrencyCode, a.sendModeCode, a.programCode, a.roleId, a.rangeFrom	  ");

		params.add(groupId);
		paramTypes.add(0);

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			//Logger.log("getGroupActiveSlabDetails :: query : " + query + "\n params : " + params + "\n result : "+ result.size(),"GroupExchangeRateUtil.jsp", "GroupExchangeRateUtil", null, Logger.INFO);
		} catch (Throwable t) {
			Logger.log("Error in getGroupActiveSlabDetails", "GroupExchangeRateUtil.java", "GroupExchangeRateUtil", t,
					Logger.CRITICAL);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}
	
	private ArrayList<String[]> getGroupActiveRateSlabDetailsProgram(String groupId,String sendModeCode,String programCode) {
		StringBuffer query = new StringBuffer();
		ArrayList<String[]> result = new ArrayList<>();
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();

		query.append(" SELECT							");
		query.append("		a.currRateId,				");
		query.append("		a.groupId,					");
		query.append("		a.sendCountryCode,			");
		query.append("		a.sendCurrencyCode,			");
		query.append("		a.recvCountryCode,			");
		query.append("		a.recvCurrencyCode,			");
		query.append("		a.sendModeCode,				");
		query.append("		a.programCode,				");
		query.append("		a.roleId,					");
		query.append("		a.rangeFrom,				");
		query.append("		a.rangeTo,					");
		query.append("		a.conversionRate,			");
		query.append("		a.groupTxnSpread,			");
		query.append("		a.isGroupSpreadApplicable,	");
		query.append("		a.rgTxnSpread,				");
		query.append("		a.isRGSpreadApplicable,		");
		query.append("		a.totalSpread,				");
		query.append("		a.flatPercFlag,				");
		query.append("		b.roleName,					");
		query.append("		b.roleType,					");
		query.append("		a.outwardFlag,				");
		query.append("		d.country,					");
		query.append("		a.txnSpread1,				");
		query.append("		a.txnSpread2				");
		query.append(" FROM								");
		query.append("		GroupCurrencyRate a,		");
		query.append("		role_mst b,					");
		query.append("		GroupCountryCurrency c,		");
		query.append("		Country d,					");
		query.append("		GrpCntCurSendModeProgram e	");
		query.append(" WHERE							");
		query.append("		a.roleId = b.roleId			");
		query.append(" AND	a.sendCountryCode = c.countryCode	");
		query.append(" AND	a.sendCountryCode = d.countryCode	");
		query.append(" AND	a.groupId = c.groupId 		");

		query.append(" AND a.sendCountryCode = e.countryCode 	");
		query.append(" AND a.groupId  = e.groupId				");
		query.append(" AND a.sendCurrencyCode = e.currencyCode	");
		query.append(" AND a.sendModeCode = e.sendModeCode		");
		query.append(" AND a.programCode = e.programCode		");
		query.append(" AND e.isActive = 'Y'						");

		query.append(" AND  c.isActive = 'Y'			");
		query.append(" AND	a.isActive = 'Y'			");
		query.append(" AND	d.isActive = 'Y'			");
		query.append(" AND	a.groupId  = ?				");
		query.append(" AND	a.sendModeCode  = ?				");
		query.append(" AND	a.programCode  = ?				");
		query.append(" AND	a.recordStatus = 'A'		");
		query.append(" ORDER BY d.displayOrder, a.sendCountryCode, a.sendCurrencyCode, a.sendModeCode, a.programCode, a.roleId, a.rangeFrom	  ");

		params.add(groupId);
		paramTypes.add(0);
		
		params.add(sendModeCode);
		paramTypes.add(0);
		
		params.add(programCode);
		paramTypes.add(0);

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			/*Logger.log(
					"getGroupActiveSlabDetails :: query : " + query + "\n params : " + params + "\n result : "
							+ result.size(),
					"GroupExchangeRateUtil.jsp", "GroupExchangeRateUtil", null, Logger.INFO);*/
		} catch (Throwable t) {
			Logger.log("Error in getGroupActiveSlabDetails", "GroupExchangeRateUtil.java", "GroupExchangeRateUtil", t,
					Logger.CRITICAL);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}

	private ArrayList<String[]> getExchangeRate(String groupId, String sendModeCode, String programCode) {

		StringBuffer query = new StringBuffer();
		ArrayList<String[]> result = new ArrayList<String[]>();
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();

		/*query.append(" SELECT                      	  							 ");
		query.append("     	sendCountryCode,      								 "); // 0
		query.append("     	sendCurrencyCode,     								 "); // 1
		query.append("     	recvCountryCode,      								 "); // 2
		query.append("     	recvCurrencyCode,     								 "); // 3
		query.append("     	conversionRate,       								 "); // 4
		query.append("     	totalspread,           								 "); // 5
		query.append("     	CONVERT(VARCHAR(20), updatedDate, 113),           	 "); // 6
		query.append("     	programCode,       							  	 	 "); // 7
		query.append("     	flatPercFlag,	           							 "); // 8
		query.append("     	outwardFlag								           	 "); // 9
		query.append(" FROM                    		  							 ");
		query.append("		(SELECT                       						 ");
		query.append("			a.*,											 ");
		query.append("          ROW_NUMBER()   		  							 ");
		query.append("				OVER (PARTITION BY                       	 ");
		query.append(
				"					sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode			 			 ");
		query.append(
				"					ORDER BY CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(10,5)) DESC ");
		query.append("		) As RN												 ");
		query.append("		FROM                      					 		 ");
		query.append("			GroupCurrencyRate a,Country b, GrpCntCurSendModeProgram c	 ");
		query.append("		WHERE							  					 ");
		query.append("			a.sendCountryCode = b.countryCode				 ");

		query.append("	AND a.sendCountryCode = c.countryCode 					 ");
		query.append("	AND a.groupId  = c.groupId								 ");
		query.append("	AND a.sendCurrencyCode = c.currencyCode					 ");
		query.append("	AND a.sendModeCode = c.sendModeCode						 ");
		query.append("	AND a.programCode = c.programCode						 ");
		query.append("	AND c.isActive = 'Y'									 ");

		query.append("		AND a.groupId = ?                  					 ");

		if (!sendModeCode.equals(""))
			query.append("		AND a.sendModeCode = ?							 ");

		query.append("		AND a.programCode = ?									 ");
		query.append("		AND a.isActive ='Y' 								 ");
		query.append("		AND b.isActive ='Y' 								 ");
		query.append("		AND recordStatus = 'A'      						 ");
		query.append("		)  currRate						 		 			 ");
		query.append(" WHERE							  						 ");
		query.append("		RN=1							  					 ");
		query.append("		ORDER BY sendModeCode							  	 "); */
		
		query.append(" SELECT                      	  							 ");
		query.append("     	sendCountryCode,      								 "); // 0
		query.append("     	sendCurrencyCode,     								 "); // 1
		query.append("     	recvCountryCode,      								 "); // 2
		query.append("     	recvCurrencyCode,     								 "); // 3
		query.append("     	conversionRate,       								 "); // 4
		query.append("     	totalspread,           								 "); // 5
		query.append("     	CONVERT(VARCHAR(20), updatedDate, 113),           	 "); // 6
		query.append("     	programCode,       							  	 	 "); // 7
		query.append("     	flatPercFlag,	           							 "); // 8
		query.append("     	outwardFlag,							           	 "); // 9		
		query.append("     	weightedBaseRate_S_I,								 "); // 10
		query.append("     	weightedBaseRate_I_R,								 "); // 11
		query.append("     	Rate,												 "); // 12
		query.append("     	interimCountryCode,									 "); // 13
		query.append("     	interimCurrencyCode,								 "); // 14
		
		query.append("		interimSendconvRate,								"); //15
		query.append("		interimRecvconvRate									"); //16
		
		query.append(" FROM                    		  							 ");
		query.append("		(SELECT                       						 ");
		query.append("			a.*, e.weightedBaseRate_I_R,e.weightedBaseRate_S_I,e.interimCountryCode,e.interimCurrencyCode,(weightedBaseRate_S_I * weightedBaseRate_I_R) as 'Rate',											 ");
		query.append("          ROW_NUMBER()   		  							 ");
		query.append("				OVER (PARTITION BY                       	 ");
		query.append("					a.sendCountryCode, a.sendCurrencyCode, a.recvCountryCode, a.recvCurrencyCode			 			 ");
		query.append("					ORDER BY CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) DESC ");
		query.append("		) As RN												 ");
		query.append("		FROM                      					 		 ");
		query.append("			GroupCurrencyRate a left join 					 "); 		
		query.append(" (select p.*, s.dealBookingFlag  from lotPosition p, GroupServices s WHERE p.groupid = s.groupid AND s.dealBookingFlag = 'Y')		");		 
		query.append("	e on a.groupId = e.groupId AND a.sendCountryCode = e.sendCountryCode AND a.sendCurrencyCode = e.sendCurrencyCode, Country b, GrpCntCurSendModeProgram c	 ");
		query.append("		WHERE							  					 ");
		query.append("			a.sendCountryCode = b.countryCode				 ");

		query.append("	AND a.sendCountryCode = c.countryCode 					 ");
		query.append("	AND a.groupId  = c.groupId								 ");
		query.append("	AND a.sendCurrencyCode = c.currencyCode					 ");
		query.append("	AND a.sendModeCode = c.sendModeCode						 ");
		query.append("	AND a.programCode = c.programCode						 ");
		query.append("	AND c.isActive = 'Y'									 ");

		query.append("		AND a.groupId = ?                  					 ");

		if (!sendModeCode.equals(""))
			query.append("		AND a.sendModeCode = ?							 ");

		query.append("		AND a.programCode = ?								 ");
		query.append("		AND a.isActive ='Y' 								 ");
		query.append("		AND b.isActive ='Y' 								 ");
		query.append("		AND a.recordStatus = 'A'      						 ");
		query.append("		)  currRate						 		 			 ");
		query.append(" WHERE							  						 ");
		query.append("		RN=1							  					 ");
		query.append("		ORDER BY sendModeCode							  	 ");

		params.add(groupId);
		paramTypes.add(0);
		if (!sendModeCode.equals("")) {
			params.add(sendModeCode);
			paramTypes.add(0);
		}

		params.add(programCode);
		paramTypes.add(0);

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			/*Logger.log("getExchangeRate : " +  query + "\n params : " + params + "\n result : " + result.size(), "GroupExchangeRateUtil.java", "GroupExchangeRateUtil", null, Logger.INFO);*/
		} catch (Throwable t) {
			Logger.log("Error in getExchangeRate", "GroupExchangeRateUtil.java", "GroupExchangeRateUtil", t, Logger.CRITICAL);
		}

		return result;
	}
	
	public ArrayList<String[]> getExchangeRateCountryWise(ArrayList reqData) {

		StringBuffer query = new StringBuffer();
		ArrayList<String[]> result = new ArrayList<String[]>();
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		
		query.append(" SELECT                      	  							 ");
		query.append("     	sendCountryCode,      								 "); // 0
		query.append("     	sendCurrencyCode,     								 "); // 1
		query.append("     	recvCountryCode,      								 "); // 2
		query.append("     	recvCurrencyCode,     								 "); // 3
		query.append("     	conversionRate,       								 "); // 4
		query.append("     	totalspread,           								 "); // 5
		query.append("     	CONVERT(VARCHAR(20), updatedDate, 113),           	 "); // 6
		query.append("     	programCode,       							  	 	 "); // 7
		query.append("     	flatPercFlag,	           							 "); // 8
		query.append("     	outwardFlag,							           	 "); // 9		
		query.append("     	weightedBaseRate_S_I,								 "); // 10
		query.append("     	weightedBaseRate_I_R,								 "); // 11
		query.append("     	Rate,												 "); // 12
		query.append("     	interimCountryCode,									 "); // 13
		query.append("     	interimCurrencyCode,								 "); // 14
		
		query.append("		interimSendconvRate,								"); //15
		query.append("		interimRecvconvRate,								"); //16
		query.append("		groupTxnSpread,										"); //17
		query.append("		rgTxnSpread											"); //18
		query.append(" FROM                    		  							 ");
		query.append("		(SELECT                       						 ");
		query.append("			a.*, e.weightedBaseRate_I_R,e.weightedBaseRate_S_I,e.interimCountryCode,e.interimCurrencyCode,(weightedBaseRate_S_I * weightedBaseRate_I_R) as 'Rate',											 ");
		query.append("          ROW_NUMBER()   		  							 ");
		query.append("				OVER (PARTITION BY                       	 ");
		query.append("					a.sendCountryCode, a.sendCurrencyCode, a.recvCountryCode, a.recvCurrencyCode			 			 ");
		query.append("					ORDER BY CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) DESC ");
		query.append("		) As RN												 ");
		query.append("		FROM                      					 		 ");
		query.append("			GroupCurrencyRate a left join 					 "); 		
		query.append(" (select p.*, s.dealBookingFlag  from lotPosition p, GroupServices s WHERE p.groupid = s.groupid AND s.dealBookingFlag = 'Y')		");		 
		query.append("	e on a.groupId = e.groupId AND a.sendCountryCode = e.sendCountryCode AND a.sendCurrencyCode = e.sendCurrencyCode, Country b, GrpCntCurSendModeProgram c	 ");
		query.append("		WHERE							  					 ");
		query.append("			a.sendCountryCode = b.countryCode				 ");

		query.append("	AND a.sendCountryCode = c.countryCode 					 ");
		query.append("	AND a.groupId  = c.groupId								 ");
		query.append("	AND a.sendCurrencyCode = c.currencyCode					 ");
		query.append("	AND a.sendModeCode = c.sendModeCode						 ");
		query.append("	AND a.programCode = c.programCode						 ");
		query.append("	AND c.isActive = 'Y'									 ");

		query.append("		AND a.groupId = ?                  					 ");
		query.append("		AND a.sendCountryCode = ?							 ");
		query.append("		AND a.sendCurrencyCode = ? 							 ");
		query.append("		AND a.recvCountryCode = ? 							 ");
		query.append("		AND a.recvCurrencyCode = ?							 ");		
		query.append("		AND a.sendModeCode = ?							 	 ");
		query.append(" 		AND a.programCode = ?								 ");
		query.append(" 		AND a.recvMode in ("+(String) reqData.get(7)+") 	 ");
		query.append("		AND a.isActive ='Y' 								 ");
		query.append("		AND b.isActive ='Y' 								 ");
		query.append("		AND a.recordStatus = 'A'      						 ");
		query.append("		)  currRate						 		 			 ");
		query.append(" WHERE							  						 ");
		query.append("		RN=1							  					 ");
		query.append("		ORDER BY sendModeCode							  	 ");

		params.add((String) reqData.get(0));
		paramTypes.add(0);
		
		params.add((String) reqData.get(1));
		paramTypes.add(0);
		
		params.add((String) reqData.get(2));
		paramTypes.add(0);
		
		params.add((String) reqData.get(3));
		paramTypes.add(0);
		
		params.add((String) reqData.get(4));
		paramTypes.add(0);
		
		params.add((String) reqData.get(5));
		paramTypes.add(0);
		
		params.add((String) reqData.get(6));
		paramTypes.add(0);

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, (String) reqData.get(0));
			/*Logger.log("getExchangeRateCountryWise : " +  query + "\n params : " + params + "\n result : " + result.size(), "GroupExchangeRateUtil.java", "GroupExchangeRateUtil", null, Logger.INFO, (String) reqData.get(0));*/
		} catch (Throwable t) {
			Logger.log("Error in getExchangeRateCountryWise", "GroupExchangeRateUtil.java", "GroupExchangeRateUtil", t, Logger.CRITICAL);
		}

		return result;
	}
	
	public String setMinConversionRate(String temp[], int getDecimalValue)
	{
		getDecimalValue = 4;
		//conversionRate
		String liveRateS = "", liveRateI = "", dealRateS = "", dealRateI = "";
		String baseRateS = "", baseRateI = "", baseRate = "";
		
		liveRateS = temp[15];
		liveRateI = temp[16];
		dealRateS = temp[10];
		dealRateI = temp[11];
		
		Logger.log("inside setMinConversionRate liveRateS :"+liveRateS+": liveRateI :"+liveRateI+": dealRateS :"+dealRateS+": dealRateI :"+dealRateI+":"+"getDecimalValue : " +getDecimalValue,  "GroupExchangeRateUtil.java", "GroupExchangeRateUtil", null, Logger.DEBUG);
		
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
		
		//conversionRate = Double.parseDouble(baseRateBD.toString());
		
		Logger.log("final rate :"+baseRateBD.toString()+":",  "GroupExchangeRateUtil.java", "GroupExchangeRateUtil", null, Logger.DEBUG);
		
		return baseRateBD.toString();
	}

}