package com.demo;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import org.json.JSONObject;

import com.api.remitGuru.component.util.NameMatch;
import com.api.remitGuru.component.util.RGUtil;

public class Test {

	public static void main(String[] args) {
		// TODO Auto-generated method stub


		double conversionRate1				= 98.056;
		double netConversionRate			= 0.0;
		double totalSpread					= 0.051000000000000004;
		
		BigDecimal netConversionRate_bd =  new BigDecimal("0");
		BigDecimal conversionRate_bd =  new BigDecimal("" + conversionRate1).setScale(2, 1);
		BigDecimal totalSpread_bd =  new BigDecimal(""+ totalSpread);
		
		
		netConversionRate_bd	= conversionRate_bd.multiply(( new BigDecimal("1")).subtract( totalSpread_bd));
		
		System.out.println("netConversionRate_bd :"+netConversionRate_bd);
		
		netConversionRate = Double.parseDouble("" +  netConversionRate_bd);
		
		String tempNetConversionRate = netConversionRate + "";
		
		System.out.println("netConversionRate :"+netConversionRate);
		
		BigDecimal netConvRate = new BigDecimal(""+netConversionRate).setScale(2, 1);
		
		netConversionRate = Double.parseDouble(""+netConvRate);
		
		tempNetConversionRate = netConversionRate + "";
		
		/*if(tempNetConversionRate.substring(tempNetConversionRate.indexOf('.')+1,tempNetConversionRate.length()).length() > txnObj.getDecimalValue()){

			tempNetConversionRate = tempNetConversionRate.substring(0,tempNetConversionRate.indexOf('.')+(txnObj.getDecimalValue()+1));
		}*/

		netConversionRate = Double.parseDouble(tempNetConversionRate);
		
		netConvRate = new BigDecimal(tempNetConversionRate).setScale(2, 1);
		
		//System.out.println("netConversionRate :"+netConversionRate);
		String customerName = "NITIN       KADAM amp;"; 
		if(!"".equals(customerName))
		{
			customerName = RGUtil.delSpaces(customerName);
			customerName = customerName.replaceAll("amp;", "&");
			//custName = getSplittedName(customerName);
		}
		
		String beneName = "Mr  HARI KISHORE  JH",beneFirstName = "",beneMiddleName = "",beneLastName = "";
		
		if(beneName != null)
		{
			beneName = beneName.trim();
			beneName = RGUtil.delSpaces(beneName);
			beneName.replaceAll("amp;", "&");
		}
		
		//System.out.println(beneName);
		
		String nextAction = "",sourceType = "",cif = "98766";
		
		if((!"RIB_USER".equals(sourceType) && "".equals(cif)))
		{
			//System.out.println("in not rib block");
		}
		
		//System.out.println("beneFirstName :"+beneFirstName+": beneMiddleName :"+beneMiddleName+": beneLastName :"+beneLastName);
		
		//System.out.println("kycFlag :"+kycFlag+" kycDate :"+kycDate+" suspendFlg :"+suspendFlg+" errorDesc :"+errorDesc);
		customerName = "NITIN       KADAM amp;   $ &percnt;%"; 
		
		customerName = customerName.replaceAll("amp;", "&").replaceAll("&excl;", "!").replaceAll("&num;", "#").replaceAll("&dollar;", "$").
				replaceAll("&commat;", "@").replaceAll("&percnt;", "%").replaceAll("&ast;", "*").replaceAll("&ast;", "*").replaceAll("&lpar;", "(").
				replaceAll("&rpar;", ")").replaceAll("&minus;", "-").replaceAll("&plus;", "+").replaceAll("&nbsp", " ").replaceAll("&colon;", ":").
				replaceAll("&semi;", ";").replaceAll("&sol;", "/").replaceAll("&sol;", "'\'");
		
		//customerName = RGUtil.replaceUniCode(customerName);
		
		//System.out.println("customerName:"+customerName);
		String senderName = "DARSHANA NINAWE",cardName = "DARSHANA D test";
		
		double matchPercent 	= 0.0;
		double matchPercentage 	= 66;
		 
		 matchPercent = NameMatch.getMaxPercentMatch((senderName), (cardName));
		 
		 //System.out.println("matchPercent :"+matchPercent);
		 
		 if(matchPercentage <= matchPercent)
	 	 {
			 System.out.println("matchPercent succces :");
	 	 }
		 else
		 {
			 System.out.println("matchPercent fail :");
	 	 }
		 
		 	double txnSumAmt = Double.parseDouble("50");
			double kycLimitAmt = Double.parseDouble("850");
			
			int kycNoOfTxnCount = Integer.parseInt("3");
			int noOfTxnCount = Integer.parseInt("2");
			
			Boolean txnFlag = true;
			Boolean limExhaustFlag = false;
			
			
			if(txnSumAmt >= kycLimitAmt) 
			{
				
				limExhaustFlag = true;
				txnFlag = false;
				
				System.out.println("in if 1 :"+limExhaustFlag);
			}	
			
			if(noOfTxnCount >= kycNoOfTxnCount)
			{
				
				limExhaustFlag = true;
				txnFlag = false;
				///System.out.println("in if 2 :"+limExhaustFlag);
			}
			
			//System.out.println("limExhaustFlag 1 :"+limExhaustFlag);
			
			if(!limExhaustFlag)
			{
				txnSumAmt = txnSumAmt + Double.parseDouble("850");
				noOfTxnCount = noOfTxnCount + 1;
				
				//Logger.log("txnSumAmt :"+txnSumAmt+":kycLimitAmt:"+kycLimitAmt+":kycNoOfTxnCount:"+kycNoOfTxnCount+":noOfTxnCount:"+noOfTxnCount, "API_Transactions.jsp", "Transactions", null, Logger.INFO,  exRateReqDto.getGroupId());
				
				if(!(txnSumAmt <= kycLimitAmt)) 
				{
					//Logger.log("inside 1st if :", "API_Transactions.jsp", "Transactions", null, Logger.INFO,  exRateReqDto.getGroupId());
					
					txnFlag = false;
				}	
				else if(!(noOfTxnCount <= kycNoOfTxnCount))
				{
					//Logger.log("inside 2nd  if :", "API_Transactions.jsp", "Transactions", null, Logger.INFO,  exRateReqDto.getGroupId());
					
					txnFlag = false;
				}
			}
			
			
			//System.out.println("limExhaustFlag  :"+limExhaustFlag);
			//System.out.println("txnFlag  :"+txnFlag);
			
			String s = "This*is#special@charcter%String!";
			s=s.replaceAll("[^a-zA-Z0-9]", " ");
			//System.out.println("String :"+s);
			int daysDiff = calculateTimeDifference("2023-05-18 14:26:40:68","2023-05-19 09:55:40:68",  "yyyy-MM-dd HH:mm:ss","ICA");
			int daysDiff1 = calculateTimeDifference("2023-05-18 14:26:40:68","2023-05-18 14:00:40:68",  "yyyy-MM-dd HH:mm:ss","ICA");
			
			System.out.println("daysDiff :"+daysDiff+"daysDiff1 :"+daysDiff1);
			
			String value = "Ms. Darshana Ninawe";
			value = value.replaceAll("Ms.", "").replaceAll("Mr.", "").replaceAll("Mrs.", "").replaceAll("Miss", "").replaceAll("Dr.", "").replaceAll("Prof.", "").
					replaceAll("Lady", "").replaceAll("Sir", "").replaceAll("Capt.", "").replaceAll("Major", "").replaceAll("Col.", "").replaceAll("The Hon.", "").
					replaceAll("Cmdr.", "").replaceAll("Brgdr.", "").replaceAll("Judge", "").replaceAll("Lord", "").replaceAll("Sir", "").replaceAll("Ma'am", "").
					replaceAll("Madam", "");
			String a = "Y";
			ArrayList<String[]> reportData = new ArrayList<String[]>();
			
			//if("Y".equals(a))
			{
				String [] temp1 = new String[2];
				
				temp1 [0] = "123456";
				temp1 [1] = "CDCI international fail for Reference No -"+"123456";
				reportData.add(temp1);
			}
			//else
			{
				String [] temp1 = new String[2];
				
				temp1 [0] = "789654";
				temp1 [1] = "Record modified successfully-"+"789654";
				reportData.add(temp1);
			}	
			
			//System.out.println(reportData.size());
			
			
			
			if(reportData != null && reportData.size() > 0)
			{
				for(int x =0; x < reportData.size(); x++)
				{
					String[] temp = reportData.get(x);
					
					//System.out.println("msg :"+temp[1]);
					
				}
			}
			
			String sse = "address'12@AS#";
			//System.out.println("sse :"+sse);
			String sse2 = URLEncoder.encode(sse);
			//System.out.println("sse 1:"+sse2);
			//System.out.println("sse 2:"+URLDecoder.decode(sse2));
			double payAmount = 0;
			String amt  = "10482.33";
			payAmount = (long)(Double.parseDouble(""+amt));
			
			System.out.println("amt:"+amt);
			System.out.println("payAmount:"+payAmount);
			
			String actCode =  "100";
			String failActCodes = "0 ,1 ,2 ,3 ,4 ,5 ,6 ,7 ,8 ,9~10~11 ,12 ,15 ,18 ,20 ,21 ,24 ,30 ,31 ,32 ,33 ,34 ,35 ,36 ,37 ,38 ,52 ,62 ,65 ,96 ,201 ,202 ,203 ,204 ,205 ,206 ,207 ,208 ,50 ,29 ,49 ,U01 ,U02 ,U03 ,U04 ,U06 ,U17 ,U28 ,U48 ,U49 ,U52 ,";
			
			System.out.println((","+actCode+",").contains(failActCodes));
			System.out.println(failActCodes.contains(actCode));
			if((","+actCode+",").indexOf(failActCodes) > -1 ) {
				System.out.println("fail:"+actCode);
			}
			DecimalFormat dfExRate = new DecimalFormat("#.00###");
			double conversionRate = 105.20;
			totalSpread = 0.0;
			String outwardFlag = "N",flatPercFlag = "F";
			
			if(flatPercFlag.equals("F"))
			{
				if(outwardFlag.equals("Y"))
				{
					netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate + totalSpread));
				}
				else
				{
					netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate - totalSpread));
				}
			}
			else
			{
				if(outwardFlag.equals("Y"))
				{
					netConversionRate	= conversionRate * (1 + totalSpread);
				}
				else
				{
					 netConversionRate_bd =  new BigDecimal("0");
					 conversionRate_bd =  new BigDecimal("" + conversionRate).setScale(2, 1);
					 totalSpread_bd =  new BigDecimal(""+ totalSpread);
					 
					netConversionRate_bd	= conversionRate_bd.multiply(( new BigDecimal("1")).subtract( totalSpread_bd));
					
					netConversionRate = Double.parseDouble("" +  netConversionRate_bd);
				}
			}
			
			//System.out.println("netConversionRate :"+netConversionRate);
			
			BigDecimal netConvRate1 = new BigDecimal(""+netConversionRate).setScale(0, 1);
			
			//if((promoObj.getPromoCode()).indexOf("~"+promoCode+"~") > -1)
			if((",CADWEB10,").indexOf("~"+"CADWEB10"+"~") > -1)
			{
				//System.out.println("inside promo");
			}
			
			//System.out.println("netConvRate1 :"+netConvRate1);
			
			
			//System.out.println("newDealRae1 :"+newDealRae1);
			
			String dealRateStr = "10.6"; // FE
			String notionalRateRange = "5"; //propfile
			String notionalRate = "10"; // DB
			
			float newDealRae1 = (float) (Float.parseFloat(notionalRate)*(Float.parseFloat(notionalRateRange)/100));
			
			float dealRateStr1 = Float.parseFloat(dealRateStr);
			
			float minRate = (Float.parseFloat(notionalRate)-newDealRae1);
			float maxRate = (Float.parseFloat(notionalRate)+newDealRae1);
			
			System.out.println("minRate :" +minRate);
			System.out.println("maxRate :" +maxRate);
			
			if(dealRateStr1 >= minRate &&  dealRateStr1 <= maxRate)
			{
				System.out.println("valid");
			}
			else
			{
				System.out.println("invalid");
			}
				
			String bookingDateTwoHours = addExtraHours("2023-11-08 07:51:42", "yyyy-MM-dd hh:mm:ss", 3);
			
			//System.out.println("bookingDateTwoHours:"+bookingDateTwoHours);
			
			String pubDate = RGUtil.getFomattedDate("dd/MM/yyyy, HH:mm:ss a", new Date());
			// System.out.println("pubDate :"+pubDate);
			
			Double IMPSLimit = Double.parseDouble("200000");
			Double transferAmountD = 300000.00;
			
			if (transferAmountD <= IMPSLimit) 
			  {
				System.out.println("in if ");
			  
			  }
			  else
			  {
				  System.out.println("in else ");
			  
			  }
	}
	
	public static String addExtraHours(String givenDate,String format,int hours) {

		String finalDate = "";
		SimpleDateFormat sdf = new SimpleDateFormat(format);

    	Calendar cal = Calendar.getInstance();
    	
    	try 
    	{
			cal.setTime(sdf.parse(givenDate));
		} 
    	catch (Throwable t) 
		{
    		t.printStackTrace();
			//Logger.log("Error in addExtraHours", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
    	
    	cal.add(Calendar.HOUR_OF_DAY, hours); 
    	
    	finalDate = sdf.format(cal.getTime());
    	
    	return finalDate;
	}

	public static String delSpaces(String str){
        int space=0;
        str = str.replaceAll("(\\r\\n|\\n|\\r)", "");
        str = str.replaceAll("\n", "");
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<str.length();i++)
        {
            if(str.charAt(i)!=' ')
            {
                sb.append(str.charAt(i));  // add character
                space=0;
            }
            else
            {
                space++;
                if(space==1){       // add 1st space
                    sb.append(" ");
                }
            }
        }
        return new String(sb.toString());
    }
	
	public static int calculateTimeDifference(String startDate, String endDate, String format,String groupId)
	{
		
		//Logger.log("In calculateTimeDifference  for : startDate : " + startDate + " endDate : " + endDate  + "  format : " + format, "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);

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
				System.out.println("result :"+result);
	
	    	}
	    	catch(Exception ex)
	    	{
	    		ex.printStackTrace();
	    		//Logger.log("Error in calculateTimeDifference  for : startDate : " + startDate + " endDate : " + endDate  + "  format : " + format, "RGUtil.java", "RGUtil", ex, Logger.CRITICAL, groupId);
	    	}
		}
		else
		{
			System.out.println("start or endDate is blank");
		}
		
		return result;
	}
	public static String createJsonRequest(Map<String, String> map) 
	{
		JSONObject requestBody 	= new JSONObject();
		
		Iterator<Entry<String, String>> it = map.entrySet().iterator();
		try
		{
			while (it.hasNext()) 
			{
				Map.Entry<String, String> pair = (Map.Entry<String, String>) it.next();
				
				requestBody.put(pair.getKey(),pair.getValue());
			}
		}
		catch(Throwable t)
		{
			//Logger.log("Error in creating json Iterator : ", "TransferRequestJSONParser.java", "readJSONRequestData", t, Logger.CRITICAL);
		}
		
		//Logger.log("created JSON request for JsonRequest : " + requestBody.toString() , "TransferRequestJSONParser.java", "readJSONRequestData", null, Logger.INFO);
		
		return requestBody.toString();
	}
}
