package com.demo;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;

import org.json.JSONException;
import org.json.JSONObject;

public class Sample {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
	/*	DecimalFormat dfExRate = new DecimalFormat("0.00");;
		
		String  a = "2.00000";
		String  b = "69.44600";
		
		Double a1 = Double.parseDouble("" + a);
		
		//System.out.println("a1 :"+a1);
		
		
		Double b1 = Double.parseDouble("" + b);
		
		//System.out.println("a1 "+a1);
		//System.out.println("b1 : "+b1);
		
		String tempNetConversionRate = b1 + "";
		
		if(tempNetConversionRate.substring(tempNetConversionRate.indexOf('.')+1,tempNetConversionRate.length()).length() > 2){

			tempNetConversionRate = tempNetConversionRate.substring(0,tempNetConversionRate.indexOf('.')+(2+1));
		}

		b1 = Double.parseDouble(tempNetConversionRate);
		
		//System.out.println("b1 :"+b1);
		
		String c = dfExRate.format(b1);
		//System.out.println("c:"+c);
		double s = Double.parseDouble("" + a) -  Double.parseDouble("" + b) ;
		
		String d = "";
		if(a1 > b1)
		 d = dfExRate.format(a1-b1);
		else
		d = "" ;
		//String e = dfExRate.format(Double.parseDouble("" + b));
		
		//System.out.println("d : "+d);
		
		DecimalFormat df = new DecimalFormat("0.00");
		
		String convRateAppl = "69.44000" , sendAmt = "557.67", fee = "3.00000",feeType = "D";
		
		Double parsedconvRateAppl = Double.parseDouble("" + convRateAppl);
		
		Double parsedFee = Double.parseDouble("" + fee);
		
		if("T".equals(feeType))
				sendAmt = df.format(Double.parseDouble(""+sendAmt) -  Double.parseDouble(""+parsedFee));
		
		//System.out.println("finalamt 2  : "+sendAmt);
		
		String finalamt1 = df.format(Double.parseDouble(convRateAppl));
		
		System.out.println("finalamt1 2  : "+finalamt1);
		
		
		String connectionTimeOut = ""; 
		
		int j = Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut);
		
	//	System.out.println(i);
		
		
		
		String pageName = "modifySendMode" , pageTitle ="" ;
		
		for(int i = 0; pageName!=null && i < pageName.length(); i++){
			if(Character.isUpperCase(pageName.charAt(i)))
				pageTitle = pageTitle + " " + pageName.charAt(i);
			else
				pageTitle = pageTitle + pageName.charAt(i);
			//System.out.println(pageTitle);
		}
	
		//System.out.println(pageTitle);
		
		double riskLmtTxnAmtDailyLimit = 0.00;
		double sendTxnAmtDailyLimit = 10002.00;
		double sendPendingAmt = 33003.67;
		
		double balance = riskLmtTxnAmtDailyLimit - (sendTxnAmtDailyLimit + sendPendingAmt);
		
		//System.out.println("balance :"+balance);
		
		String mydate = "02-01-2021";
		
		DateFormat dformat1 = new SimpleDateFormat("dd-MMM-yyyy");
		
		String Sdate = "";
		
		try {
			java.util.Date dp = dformat1.parse(mydate);
			
			 Sdate = dformat1.format(dp);
			
			System.out.println("Sdate 1 :"+Sdate);
			
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		DateFormat dformat2 = new SimpleDateFormat("dd/MM/yyyy");
		DateFormat df2			 = new SimpleDateFormat("yyyy-MM-dd");
		
		

		try {
			java.util.Date dp = dformat2.parse(Sdate);
			
			String Sdate1 = df2.format(dp);
			
			//System.out.println("Sdate 2 :"+Sdate1);
			
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
				
		//System.out.println(RGUtil.getFomattedDate("YYYY/MM/dd", new Date()));
		
		String ee = "8495ab78-ddc1-4551-9ca4-a3c0400f3b9e";
		String ff = "cvfs4mJoJI9hPh8jciIiTzbsoj1eZQw9";
		String uu = "8495ab78-ddc1-4551-9ca4-a3c0400f3b9e:cvfs4mJoJI9hPh8jciIiTzbsoj1eZQw9";
		
		if(uu.equals(ee + ":" + ff))
		{
			System.out.println("true");
		}
		else
			System.out.println("false");
		//System.out.println("i = "+i);

	
		String disbType = "";
		
		if("IMPS".equals(disbType))
		{
			//imps
		}
		else if("IFT".equals(disbType))
		{
			//cdci
		}
		else if("NEFT".equals(disbType))
		{
			//montrem
		}
		else
		{
			
		}*/
		/*ArrayList data =new ArrayList();
		data.add("a");
		data.add("b");
		data.add("c");
		String fileData = "";
		
		
			
			int recordDataSize = data.size();

			for (int j = 0;j <recordDataSize ;j++ )
			{
				fileData += ""+data.get(j)+"";

				if (j != recordDataSize - 1)
				{
					fileData += "|";
				}
				else
				{
					if (j != data.size() - 1)
					{
						fileData +="\r\n";
					}
					//else
					//	fileData += "^";
				}
			}
		
		
		//System.out.println("fileData :"+fileData);
			
			String promoValue = "";
		
			BigDecimal parsePromoValue = new BigDecimal(promoValue).setScale(1, 3);
			
			System.out.println("parsePromoValue :"+parsePromoValue);
			
			 */
		
		HashMap<String, String> fiMap = new HashMap<String, String>();
		
		fiMap.put("AccountNum", "Darshana Ninawe");
		fiMap.put("CustId", "123456789");
		fiMap.put("DOB", "22-02-1996");
		
		fiMap.put("JT_Name", "Kishna Biswas");
		fiMap.put("JT_cust_id", "1234567891");
		fiMap.put("JT_DOB", "28-03-1996");

		fiMap.put("JT_Name1", "Shubhangi Mohije");
		fiMap.put("JT_cust_id1", "1234567891");
		fiMap.put("JT_DOB1", "27-03-1996");
		
		String firstName  ="Shubhangi" ,lastName = "Mohije", resDOB = "";
		
		if(null != fiMap && fiMap.size() > 0)
		{
			//integrationFlag = fiMap.get("intgCallFlag") == null ? "" : fiMap.get("intgCallFlag") ;
			//response2	 	= fiMap.get("status") == null ? "" : fiMap.get("status");
			
			if(((fiMap.get("AccountNum").toUpperCase()).indexOf(firstName.toUpperCase()) > -1 ) && ((fiMap.get("AccountNum").toUpperCase()).indexOf(lastName.toUpperCase()) > -1))
			{
				resDOB = fiMap.get("DOB");
			}
			else if(((fiMap.get("JT_Name").toUpperCase()).indexOf(firstName.toUpperCase()) > -1 ) && ((fiMap.get("JT_Name").toUpperCase()).indexOf(lastName.toUpperCase()) > -1))
			{
				resDOB = fiMap.get("JT_DOB");
			}
			else if(((fiMap.get("JT_Name1").toUpperCase()).indexOf(firstName.toUpperCase()) > -1 ) && ((fiMap.get("JT_Name1").toUpperCase()).indexOf(lastName.toUpperCase()) > -1))
			{
				resDOB = fiMap.get("JT_DOB1");
			}
			else if(((fiMap.get("JT_Name2").toUpperCase()).indexOf(firstName.toUpperCase()) > -1 ) && ((fiMap.get("JT_Name2").toUpperCase()).indexOf(lastName.toUpperCase()) > -1))
			{
				resDOB = fiMap.get("JT_DOB2");
			}
			else if(((fiMap.get("JT_Name3").toUpperCase()).indexOf(firstName.toUpperCase()) > -1 ) && ((fiMap.get("JT_Name3").toUpperCase()).indexOf(lastName.toUpperCase()) > -1))
			{
				resDOB = fiMap.get("JT_DOB3");
			}
		}
		//System.out.println("dob : "+resDOB);
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		Date d = new Date();
		
		
		
		//System.out.println(RGUtil.getFomattedDate("yyyy-MM-dd'T'HH:mm:ss.SSS Z", new Date()));
		
		String res= "001FFF_OK1ICICI           43032971E8387A_P                                                43032971E8387A_P                                                                                                                                                                                                                                                 I01               ORP                     IN_LIAB_ORP                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             2021/07/12 15:22:38                                                                                        8704722|I|Daud Ibrahim|07-09-2001 00: 00: 00|Male|IN||CZWPR5098A||GH|Premise|GG12|GH12|GG12|BH12|GG12|365782||MH|IND|dfg|ert|xf|er|dftert|fgdg|dfg|400782||HR|IND|9685217236|||||?No suspect detected by OFAC-Agent.\r\n" + 
				" SystemId:\r\n" + 
				" Associate:";
		
		
		
		//System.out.println("res : "+res.substring(3, 9));
		
		DecimalFormat df = new DecimalFormat("0.##");
		
		///System.out.println(df.format(Double.parseDouble("10000000.00")));
		
		
		
		
		
		String proofs = "{\r\n" + 
				"        \"face\": {\r\n" + 
				"            \"proof\": \"https://api.shuftipro.com/storage/jys9KrGWtC7w3ciBsz2rwV2PKvemqdt63jH3cCoX3XZA9PMByFiH8fvV2hpVArGt/face/proof.jpeg?access_token=2c7cc566111e763c8f695e2f2dd742c98031be52\"\r\n" + 
				"        },\r\n" + 
				"        \"document\": {\r\n" + 
				"            \"proof\": \"https://api.shuftipro.com/storage/jys9KrGWtC7w3ciBsz2rwV2PKvemqdt63jH3cCoX3XZA9PMByFiH8fvV2hpVArGt/document/proof.jpeg?access_token=2c7cc566111e763c8f695e2f2dd742c98031be52\"\r\n" + 
				"        }\r\n" + 
				"    }";
		
		JSONObject jsonProofObject = null;
		try {
			jsonProofObject = new JSONObject(proofs);
		} catch (JSONException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		
		System.out.println("jsonProofObject :"+jsonProofObject);

		try 
		{	
			//JSONObject jsonChildObject1 = (JSONObject)jsonProofObject.get("proofs");
			Iterator iterator1  = jsonProofObject.keys();
			String key1 = null;
			while(iterator1.hasNext())
			{
				key1 = (String)iterator1.next();
				
				if(key1.equals("face") || key1.equals("document"))
				{
					
					JSONObject jsonChildObject2 = (JSONObject)jsonProofObject.get(key1);
					
					String path =	(String)jsonChildObject2.get("proof");
					
					//System.out.println("path :"+path);
				}
			}
		}
		catch (Exception e) {
			// TODO: handle exception
		}
		String msg ="{K|IUK2021090000055|060920211556|PBAPI000000|787979}";
		
		if (msg !=null && !msg.isEmpty()) {
			// remove first and last character ; brackets
			msg = msg.substring(1, msg.length() - 1);
		}
		
		
		

		String[] split = msg.split("\\|");
		String statusCode = "", reason = "";

		String statusSymbol = split[0];
		String uniqueRefNo = split[1];
		String dateTime = split[2];
		switch (statusSymbol) {
		case "S":
			statusCode = split[3];
			break;
		case "R":
			statusCode = split[3];
			reason = split[4];
			break;
		case "P":
			statusCode = split[3];
			break;
		case "F":
			reason = split[3];
			statusCode = split[4];
			break;
		default:
			reason = split[3];
			statusCode = split[4];
			break;
		}
		
		System.out.println("statusCode"+statusCode);
		
	}
	
	public static String getStringFomattedDate(String format,String date)
	{
		SimpleDateFormat f = new SimpleDateFormat(format);
		
		Date date1=null;
		
		try {
			 date1= new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(date);
		} catch (ParseException e) {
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
}


