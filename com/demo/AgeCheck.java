package com.demo;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;


public class AgeCheck {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		String dob = "1996-02-22";
		String senderFirstName ="Divya",pdfPassword ="";
		String[] dobArr = dob.split("-");
		
		String sDob = dobArr[2]+""+dobArr[1]+""+dobArr[0].substring(2,4);
		
		if(senderFirstName.length() > 4)
			pdfPassword = senderFirstName.substring(0,4)+""+sDob; //First four letter of Name and DOB (DDMM)
		
		//System.out.println("pdfPassword :"+pdfPassword);
		
		String bookingdate1 = "2022-05-05 07:57:37 PM";
		
		String bookingDateTwoHours = addExtraHours(bookingdate1, "yyyy-MM-dd hh:mm:ss a", 2);
		
		String date = getStringFomattedDate( "hh:mm a 'GMT' dd MMM, yyyy", bookingDateTwoHours,"yyyy-MM-dd hh:mm:ss a");
		

		String bookingDateTwoHours1 =addExtraHours("2022-05-17 10:21:00 +01:00", "yyyy-MM-dd HH:mm:ss ", 3);
				

		
		System.out.println("bookingDateTwoHours1 :"+bookingDateTwoHours1);
		
		SimpleDateFormat formatter2 = new SimpleDateFormat("yyyy-MM-dd HH:mm"); 
		SimpleDateFormat formatter1 = new SimpleDateFormat("dd/MM/yyyy, HH:mm 'BST'");
		

		try {
			System.out.println("formatted :"+formatter1.format(formatter2.parse(bookingDateTwoHours1)));
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		




		String bookingDateTwoHours3 = addExtraHours("2022-05-17 10:21:00 +01:00", "yyyy-MM-dd HH:mm:ss", 3);
						
		
		SimpleDateFormat formatter5 = new SimpleDateFormat("dd/MM/yyyy, HH:mm 'BST'");
		SimpleDateFormat formatter4 = new SimpleDateFormat("yyyy-MM-dd HH:mm"); 
		
		
		try {
			formatter5.format(formatter4.parse(bookingDateTwoHours));
			SimpleDateFormat formatter3 = new SimpleDateFormat("yyyy-MM-dd hh:mm a");
			formatter3.format(formatter4.parse(bookingDateTwoHours));
			
			System.out.println(""+formatter5.format(formatter4.parse(bookingDateTwoHours)));
			System.out.println(""+formatter3.format(formatter4.parse(bookingDateTwoHours)));

		

		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		//System.out.println(getStringFomattedDate("yyyy-MM-dd '01:01 AM'","2022-05-07 00:00:00"));
		
		String encLastName = "Test", name = "";
		if(encLastName.length() > 4)
			name = encLastName.replaceAll("\\w(?=\\w{4})","*");
		else
			name = encLastName.replaceAll("\\w(?=\\w{1})","*");
		
		//System.out.println("name :"+name);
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
			//Logger.log("Error in addExtraHours", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
    	//System.out.println(cal.getTime());
    	cal.add(Calendar.HOUR_OF_DAY, hours); 
    	
    	finalDate = sdf.format(cal.getTime());
    	
    	//System.out.println("finalDate :"+finalDate);
    	
    	return finalDate;
	}

	public static String getStringFomattedDate(String format,String date,String format1)
	{
		SimpleDateFormat f = new SimpleDateFormat(format);
		
		Date date1=null;
		
		try 
		{
			 date1= new SimpleDateFormat(format1).parse(date);
		} 
		catch (ParseException e)
		{
			e.printStackTrace();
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
}
