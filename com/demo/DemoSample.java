package com.demo;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;

public class DemoSample {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
	
		String customerName = "NITIN KADAM",
				accountName = "NEha KADAM", 
				jHName1 	= "ASHWINI AMIN", 
				jHName2 	= "NITIN KADAM", 
				jHName3 	= "KUMAR KADAM", 
				jHName4 	= "SHEETAL RANPURA";
		
		String firstName= "~"+"NITIN"+"~" , lastName = "~"+"Kadam"+"~";
		
		LinkedHashMap<String, String> nameMap = new LinkedHashMap<String, String>();

		String sName = "";
				
		if(!"".equals(customerName))
		{
			sName = "";
			sName = getSplittedName(customerName);
		
			//System.out.println("sName :"+sName);
			
			nameMap.put("customerName", sName);
		}
		
		if(!"".equals(accountName))
		{
			sName = "";
			sName = getSplittedName(accountName);
		
			//System.out.println("sName :"+sName);
			
			nameMap.put("accountName", sName);
		}
		
		if(!"".equals(jHName1))
		{
			sName = "";
			sName = getSplittedName(jHName1);
		
			//System.out.println("sName :"+sName);
			
			nameMap.put("jHName1", sName);
		}
		
		if(!"".equals(jHName2))
		{
			sName = "";
			sName = getSplittedName(jHName2);
		
			//System.out.println("sName :"+sName);
			
			nameMap.put("jHName2", sName);
		}
		
		if(!"".equals(jHName3))
		{
			sName = "";
			sName = getSplittedName(jHName3);
		
			//System.out.println("sName :"+sName);
			
			nameMap.put("jHName3", sName);
		}
		
		if(!"".equals(jHName4))
		{
			sName = "";
			sName = getSplittedName(jHName4);
		
			//System.out.println("sName :"+sName);
			
			nameMap.put("jHName4", sName);
		}
		//System.out.println("benefit : "+benefit);
		
		//Date d = new Date();
	
		DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy"); 
		//System.out.println(RGUtil.addExtraDays(dateFormat.format(Calendar.getInstance().getTime()), "dd-MM-yyyy", 1));
		
		SimpleDateFormat sdf = new SimpleDateFormat( "dd-MM-yyyy");
		String today = sdf.format(new Date());
		
		String idExpiry = "2030-03-11";
		
		//RGUtil rgUtil = new RGUtil();
		int calDiffValue = calculateDaysDifference(idExpiry, today,"dd-MM-yyyy","IUK");
		
		
		//System.out.println("calDiffValue :"+calDiffValue);
		String rate = "87.1519";
				
		//System.out.println("actualRate :"+actualRate);
		
		String str = "Flat 456 House 123";

		String digits = str.replaceAll("[^0-9]", "");

		//System.out.println("digits :"+digits);
		
		BigDecimal senderCharges =  new BigDecimal("2").setScale(4, 3);
		BigDecimal finalSendAmt2 =  new BigDecimal("100").setScale(4, 3);
		BigDecimal finalSendAmt3 =  new BigDecimal("50").setScale(4, 3);
		
		BigDecimal senderCharges1  = senderCharges.multiply(finalSendAmt2).divide(finalSendAmt3);
		
		//SiteValidations siteValidation = new SiteValidations();
		//System.out.println("senderCharges1 :"+senderCharges1);
		
		//if(false == siteValidation.checkDecimalDigits("amount", "label.common.amount", "1.3456",5,2))
		{
			System.out.println("Send Amount can not have more digits than "+2+" after decimal");
		}
		
		BigDecimal accBalBD = new BigDecimal("0");
		
		String accBalApi = "100012299";
		
		accBalBD = parseBalAmt(accBalApi).setScale(2, 1);
		
		System.out.println("accBalBD :"+accBalBD);
		String groupId = "ICA",channelId = "CAORP21_ANDROID",key = null;
		if(("ICA".equalsIgnoreCase(groupId) && (null == key || "".equalsIgnoreCase(key)) && ("CAORP21_Android".equalsIgnoreCase(channelId) || "CAORP21_IOS".equalsIgnoreCase(channelId)))
				 ||("IUK".equalsIgnoreCase(groupId) && (null == key || "".equalsIgnoreCase(key)) && ("UKORP21_Android".equalsIgnoreCase(channelId) || "UKORP21_IOS".equalsIgnoreCase(channelId))))
		{
			System.out.println("inside if");
		}
		else
		{
			System.out.println("inside else");
		}
		
		String nationality = "";
		
		if(null != nationality || "".equals(nationality))
		{
			if(!nationality.matches("^[A-Za-z]+$"))
			{
				nationality = "XX";
			}
		}
		else
			nationality = "XX";
		
		System.out.println("nationality :"+nationality);
	}
	
	public static BigDecimal parseBalAmt(String accBalApi)
	{
		BigDecimal accBal = new BigDecimal("0");
		BigDecimal dividend = new BigDecimal("100");
		
		try
		{
			if(null != accBalApi && !"".equals(accBalApi))
			{
				accBal = new BigDecimal(accBalApi);
				
				accBal = accBal.divide(dividend);
			}
		}
		catch(Throwable t)
		{
			//Logger.log("Error while parsing amount :"+accBalApi+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL);
		}
		return accBal;
	}
	
	public static int calculateDaysDifference(String startDate, String endDate, String format,String groupId)
	{
		int result = -1;
		
		if(!"".equals(startDate) && !"".equals(endDate))
		{
	    	try
	    	{
	    		SimpleDateFormat sdf = new SimpleDateFormat( format);
	        	Date date1 = sdf.parse(startDate);
	        	Date date2 = sdf.parse(endDate);
				
				String diff =""+((date2.getTime() - date1.getTime())/(1000*60*60*24));
				result = Integer.parseInt(diff);
	
	    	}
	    	catch(Exception ex)
	    	{
	    		ex.printStackTrace();
	    		//Logger.log("Error in calculateDaysDifference1  for : startDate : " + startDate + " endDate : " + endDate  + "  format : " + format, "RGUtil.java", "RGUtil", ex, Logger.CRITICAL, groupId);
	    	}
		}
		else
		{
			System.out.println("start or endDate is blank in calculateDaysDifference");
			//Logger.log("start or endDate is blank in calculateDaysDifference", "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);
		}
		
		return result;
	}
	
	public static String getAccountNumberDetails(String modifyPvtDataField125)
	{
	  String accountNumbers = "";
	  ArrayList<String> lstData = new ArrayList<String>();
        try
        {
            String [] array = modifyPvtDataField125.split("(?<=\\G.{139})") ;
       
            //System.out.println(java.util.Arrays.toString(array));
            for(int i=0; i < array.length ; i++)
            {
                String strData = array[i];
                String accountNumber = strData.substring(0,16);
                String strAccountType = strData.substring(16, 19);
                String accBalanceCurrency = strData.substring(19, strData.length());
               
                if(accBalanceCurrency.indexOf("CAD") > -1)
                {
	                lstData.add(accountNumber+"~"+strAccountType);   
	                
	                if("CAA".equalsIgnoreCase(strAccountType) || "SBA".equalsIgnoreCase(strAccountType))
	                {
	                	accountNumbers = accountNumbers + accountNumber+"~"+strAccountType+":";
	                }
                }
            }
        }
        catch(Exception ex)
        {
            ex.printStackTrace();
        }
        return accountNumbers;
	}
	
	private static String getSplittedName(String sname)
	{
		String name = "", beneFirstName = "", beneMiddleName = "", beneLastName = "";
		
		if(sname.indexOf(" ") > -1)
		{
			String temp[] = sname.split(" ",-1);
			
			if(temp.length == 3)
			{
				beneFirstName = temp[0]+"~";
				beneMiddleName = temp[1]+"~";
				beneLastName = temp[2]+"~";
			}
			else if(temp.length == 2)
			{
				beneFirstName = temp[0]+"~";
				beneLastName = temp[1]+"~";
			}
			else
			{
				beneFirstName = temp[0]+"~";
			}
		}
		else
		{
			beneFirstName = sname;
		}
		
		name = "~"+beneFirstName+" "+"~"+beneLastName;
		
		
		return name;
		
	}

}
