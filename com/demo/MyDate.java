package com.demo;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.web.controller.SiteValidations;

public class MyDate {

//	//public static void main(String[] args) {
//		// TODO Auto-generated method stub
//		
//		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS");
//		SimpleDateFormat sdf1 = new SimpleDateFormat("dd-MM-YYYY");
//		
//		String kycDate = "2021-10-08 14:47:31.19";
//	
//		
//		Date dbDate = null;
//		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");      
//		
//		// Parse sDate.
//		try
//		{
//			dbDate = (Date)dateFormat.parse(kycDate);
//		}
//		catch (Exception t) 
//		{
//			//Logger.log("Error while parsing  date", "API_Integrations.java", "iCoreCIF_Integrations", t, Logger.CRITICAL, groupId);
//		}
//		
//		System.out.println(sdf1.format(dbDate));
//		try {
//			Date parseKYCDate = sdf.parse(kycDate);
//			Date today = new Date();
//			//System.out.println(parseKYCDate);
//			System.out.println(today);
//			System.out.println("1 :"+sdf.format(today));
//			System.out.println("2 :"+sdf1.format(new Date()));
//			
//			if(parseKYCDate.before(today))
//			{
//				//System.out.println("before");
//			}
//			else
//			{
//				//System.out.println("after");
//			}
//		} catch (ParseException e1) {
//			// TODO Auto-generated catch block
//			e1.printStackTrace();
//		}
//		String dob1 = "1996-02-22";
//		String[] dobArr = dob1.split("-");
//		
//		String sDob = dobArr[2]+""+dobArr[1];
//		//System.out.println("sDob :"+sDob);
//		DateFormat sd = new SimpleDateFormat("yyyy-MM-dd");
//		SimpleDateFormat sd1 = new SimpleDateFormat("dd-MM-YYYY");
//		
//		
//		Date dob = null ;
//		
//		if(null != kycDate && !"".equals(kycDate))
//		{
//			try 
//			{
//				dob = sd.parse(kycDate);
//				//System.out.println(dob);
//			} 
//			catch (ParseException e) 
//			{
//				//Logger.log("Error while calling parsing dob", "API_Integrations.java", "iCoreCIF_Integrations", e, Logger.CRITICAL, groupId);
//			}
//		}
		
		private static char charAt;

		//System.out.println("test:"+RGUtil.getStringFomattedDate("yyyy-MM-dd hh:mm a", "2021-11-11 19:38:00.0"));
		public static void main(String[] args) {
			
		
		//String income= "\\u00A350,000 or below".replaceAll("\\\\", "\\");
		//System.out.println(income);
		
		/*try {
			//System.out.println("val :"+java.net.URLEncoder.encode("&quot;","UTF-8"));
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		*/
			
			String response = "{";
			
			response += "\"MessageType\": \"1210\",";
			response += "\"ProcCode\": \"ORP0121\",";
			response += "\"groupId\": \"ICA\",";
			response += "\"requestId\": \"1234\",";
			response += "\"responseId\": \"1234\",";
			response += "\"responseType\": \"1234\",";
			response += "\"count\": \"1234\"}";
			
			String xssErrRow  = "1,3,2,6";
			
			//System.out.println(xssErrRow.indexOf(","));
			
			if(!(xssErrRow.indexOf(",") > -1))
				xssErrRow  = xssErrRow +""+"2";
			else
				xssErrRow  = xssErrRow +""+"1"+",";
			//System.out.println(xssErrRow);
			
			//System.out.println("xssErrRow : "+xssErrRow.charAt(xssErrRow.length()-1));
			
			//System.out.println(xssErrRow.substring(0, xssErrRow.length() - 1));
			
			ArrayList intgData =  new ArrayList();
			intgData.add(0, "CDCI_BENE_VALIDATIONS");
			intgData.add(1, "IMPS_BENE_VALIDATIONS");
			intgData.add(2, "ICORE_DEDUPE");
			intgData.add(3, "CAR_INTEGATION");
			
			
			for (int i = 0; i < intgData.size(); i++) {
				
				
				String intgname = (String) intgData.get(i);
				
				//System.out.println("intgname : "+intgname);
				
				
				//resultData = rgUserCntrl.getRepositoryItemsFromFile(intgname,params,paramTypes,selectedGroupId);
			//	/ogger.log("resultData :"+resultData.size(), "integrationReqResReport.jsp", "integrationReqResReport", null, Logger.INFO);
				
				//resultData = intgData.get(0);
			}
			
			String dates = "2020-08-09";
			
			if(null != dates && !"".equals(dates))
			{
		    	DateFormat sdf  = new SimpleDateFormat("yyyy-MM-dd");
				DateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
	
				try 
				{
					Date date2 = sdf.parse(dates);
					dates = sdf1.format(date2);
				}
				catch(Throwable t)
				{
					t.printStackTrace();
					//Logger.log(" Error while calling parsing  dtobirth : " + t, "API_Integrations.java", "TU_Integrations", t, Logger.CRITICAL,remitAPIReqDto.getGroupId());
				}
				
				
			}
			System.out.println("dates : "+dates);
			
			//System.out.println("resposne : "+response);
			String reqForType = "RECV", groupId = "ICA";
			double nameMatchPercent = 0.0;
			
			nameMatchPercent = 100;
			
			//System.out.println("new date :"+RGUtil.getFomattedDate("YYYY-MM-dd", new Date()));
			
			//System.out.println("date :"+RGUtil.getStringFomattedDate("yyyyMMddHHmmss", "2021-12-28 15:36:47.960"));
			String value = "HARROWLONDON";
			
			//System.out.println("value :"+value.toString());
			SiteValidations siteValidation = new SiteValidations();	
			
			//System.out.println(siteValidation.validateAddress("address2", "address2", "HARROWLONDON"));
			//System.out.println(siteValidation.checkSpaceValueEntered("address2", "address2", "HARROWLONDON"));
			//System.out.println(siteValidation.validateLength("address2", "address2", "HARROWLONDON", 1, 500));
			String sDob = "1960-07-09";
			SimpleDateFormat sd = new SimpleDateFormat("yyyy-MM-dd");
			SimpleDateFormat sd1 = new SimpleDateFormat("dd-MM-yyyy");
			Date dob = null ;
			
			if(null != sDob && !"".equals(sDob))
			{
				try 
				{
					dob = sd.parse(sDob);
					sDob = sd1.format(dob);
				} 
				catch (ParseException e) 
				{
					Logger.log("Error while calling parsing dob", "API_Integrations.java", "iCoreCIF_Integrations", e, Logger.CRITICAL, groupId);
				}
			}
			
			//System.out.println("sDob : "+sDob);
			String onlyNumber = "7894561363211111";
			
			//System.out.println(Integer.parseInt(onlyNumber.substring(0, 8)));
			
			//System.out.println(""+Integer.parseInt((onlyNumber).substring(0, (onlyNumber).length()-2)));
			
			String cardName = "dipti",firstName = "dipti",lastName = "lahane",cardFirstName = "", cardLastName = "";
			
			 if(null != cardName && !"".equals(cardName))
			 {
				 if(cardName.indexOf(" ") > -1)
				 { 
					 try
					 {
						cardFirstName = cardName.split(" ")[0];
						cardLastName = cardName.split(" ")[1];
					 }
					 catch(Throwable t)
					 {
						//Logger.log("Error while splitting cardName : " + cardName, "API_Transactions.java", "Transactions", t, Logger.CRITICAL, globalPayDataRequestDTO.getGroupId());
					 }
				 }
			 }
			 
			 /*System.out.println("cardName :"+cardName+" cardFirstName :"+cardFirstName + " cardLastName  :"+cardLastName + "  firstName :"+firstName + " lastName :"+lastName);
			 
			 if((cardName.indexOf(" ") > -1 && !((firstName).equals(cardFirstName) && (lastName).equals(cardLastName))))
			 {
				 System.out.println("inside first if");
			 }
			 else if(!(cardName.indexOf(firstName) > -1 && cardName.indexOf(lastName) > -1))
			 {
				 System.out.println("inside second if");
			 }
			 else
			 {
				 System.out.println("Success");
			 }*/
			 
			 //RGUtil.addExtraDays("2022-03-08 11:32:56.440", "yyyy-MM-dd", 2);
			 System.out.println("date :"+addExtraDays("2022-03-08 23:32:56.440", "yyyy-MM-dd hh:mm:ss", 2));
			 
			// System.out.println("date 2 :"+getStringFomattedDate("yyyy-MM-dd hh:mm a", "2022-08-05 10:01:00.000","yyyy-MM-dd hh:mm:sss"));
			 System.out.println("date 2 :"+getStringFomattedDate("yyyy-MM-dd HH:mm:ss:sss" , "2022-10-03 03:12 AM","yyyy-MM-dd HH:mm a"));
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
				Logger.log("Error parsing date  " , "RGUtil.java","RGUtil", null, Logger.DEBUG);
			}
			
			String formattedDate = "";
			if(null == date1)
				formattedDate =  f.format(new Date());
			else
				formattedDate = f.format(date1);
			
			return formattedDate;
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
				e.printStackTrace();
			}
			
			String formattedDate = "";
			if(null == date1)
				formattedDate =  f.format(new Date());
			else
				formattedDate = f.format(date1);
			
			return formattedDate;
		}
		
		
		public static String addExtraDays(String givenDate,String format,int noOFdays) {

			String finalDate = "";
			SimpleDateFormat sdf = new SimpleDateFormat(format);

	    	Calendar cal = Calendar.getInstance();
	    	
	    	try 
	    	{
				cal.setTime(sdf.parse(givenDate));
			} 
	    	catch (Throwable t) 
			{
				//Logger.log("Error in addExtraDays", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
			}
	    	
	    	cal.add(Calendar.HOUR_OF_DAY, noOFdays); 
	    	
	    	finalDate = sdf.format(cal.getTime());
	    	
	    	return finalDate;
		}	

}
