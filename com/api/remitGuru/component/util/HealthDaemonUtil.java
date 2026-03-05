package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class HealthDaemonUtil {
	
	SQLRepository repository;
	
	public HealthDaemonUtil(){

		repository = new SQLRepository();
	}
	
	/**********************************************************************************
	*  createed Date:	03-OCT-2025
	*  Version:	1.00
	*  Author	:	Darshana Ninawe
	***********************************************************************************/
	
	public static String getCurrentHour()
    {
    	String currentHour = "";
    	
    	try
    	{
    		Date d = Calendar.getInstance().getTime(); // Current time
    		SimpleDateFormat sdf1 = new SimpleDateFormat("HH"); // Set your date format
    		currentHour = sdf1.format(d); // Get Date
    	}
    	catch(Throwable t)
    	{
    		Logger.log("Error in getCurrentHour()", "HealthDaemons.jsp", "HealthDaemons", t, Logger.CRITICAL);
    	}
    	
    	return currentHour;
    }
    
    public static String getCurrentMinutes(int bufferTime)
    {
    	String currentMin = "";
    	
    	try
    	{
    		Calendar cal = Calendar.getInstance();

    		int currentMinute = cal.get(Calendar.MINUTE);
    		
    		Logger.log("currentMinute:"+currentMinute, "HealthDaemons.jsp", "HealthDaemons", null, Logger.INFO);
    		
    		if (currentMinute >= 0 && currentMinute <= (bufferTime + 5)) 
    		{
    			currentMin= "00:00";
    		}
    		else if (currentMinute >= 15 && currentMinute <= (bufferTime + 15)) 
    		{
    			currentMin= "15:00";
    		}
    		else if (currentMinute >= 30 && currentMinute <= (bufferTime + 30)) 
    		{
    			currentMin= "30:00";
    		}
    		else if (currentMinute >= 45 && currentMinute <= (bufferTime + 45)) 
    		{
    			currentMin= "45:00";
    		}
    		else
    		{
    			currentMin= "00:00";
    		}
    		
    		/*if (currentMinute < 45) 
    		{
    		   // cal.set(Calendar.MINUTE, 45);
    			currentMin= "45:00";
    		}
    		if (currentMinute < 30) {
    			//cal.set(Calendar.MINUTE, 30);
    			currentMin= "30:00";
    		}
    		if (currentMinute < 15) {
    		   // cal.set(Calendar.MINUTE, 15);
    			currentMin= "15:00";
    		}
    		if (currentMinute >= 45) 
    		{
    			cal.set(Calendar.HOUR_OF_DAY, cal.get(Calendar.HOUR_OF_DAY) + 1);
    			//cal.set(Calendar.MINUTE, 0);
    			currentMin= "00:00";
    		}*/
    	}
    	catch(Throwable t)
    	{
    		Logger.log("Error in getCurrentMinutes()", "HealthDaemons.jsp", "HealthDaemons", t, Logger.CRITICAL);
    	}
    	
    	return currentMin;
    }

    public static String getDaemonEndTime(String startTime,int bufferTime)  
    {
    	String strEndTime = "";
    	
    	try 
    	{
    		String currentDate = getCurrentDate();
    		
    		SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
    		SimpleDateFormat sdf1 = new SimpleDateFormat("HH:mm:ss"); // Set your date format
    		
    		Date date1 = sdf.parse(currentDate+" "+ startTime);
    		Calendar cal = Calendar.getInstance();
    		cal.setTime(date1);
    		
    		cal.add(Calendar.MINUTE, bufferTime);
    		
    		Date d = cal.getTime();			
    		
    		strEndTime = sdf1.format(d); 
    		
    	} 
    	catch(Throwable t)
    	{
    		Logger.log("Error in getDaemonEndTime()", "HealthDaemons.jsp", "HealthDaemons", t, Logger.CRITICAL);
    	}
    	return strEndTime;
    }

    public static String getDaemonLastExecutedTime(String strDaemonLastExecutionTime)
    {
    	String currentTime = "";
    	try
    	{
    		SimpleDateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");  
    		Date date1=formatter1.parse(strDaemonLastExecutionTime);
    				  
    		SimpleDateFormat sdf1 = new SimpleDateFormat("HH:mm:ss"); // Set your date format
    		currentTime = sdf1.format(date1);				
    	}
    	catch(Throwable t)
    	{
    		Logger.log("Error in getDaemonLastExecutedTime()", "HealthDaemons.jsp", "HealthDaemons", t, Logger.CRITICAL);
    	}
    	return currentTime;
    }

    public static boolean checkDaemonLastExecutionTimeMatch(String lastDaemonRunDate, String daemonStartTime, String daemonEndTime)
    {
    	String strDaemonLastExecutionTime = "";
    	boolean isLastExecuteMatch = false;
    	
    	try
    	{
    		Date now = new Date();
    		SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
    		String strCurrDate = sdfDate.format(now);
    	
    		Date  d = sdfDate.parse(lastDaemonRunDate);
    	
    		String strDaemonDate = sdfDate.format(d);
    		
    		Date currentDate =  sdfDate.parse(strCurrDate);
    		Date daemonDate =  sdfDate.parse(strDaemonDate);
    		
    		if (currentDate.equals(daemonDate))
    		{			
    			strDaemonLastExecutionTime = getDaemonLastExecutedTime(lastDaemonRunDate);
    			
    			isLastExecuteMatch = isTimeWith_in_Interval(strDaemonLastExecutionTime, daemonStartTime, daemonEndTime);
    		}
    	}
    	catch(Throwable t)
    	{
    		Logger.log("Error in checkDaemonLastExecutionTimeMatch()", "HealthDaemons.jsp", "HealthDaemons", t, Logger.CRITICAL);
    	}
    	return isLastExecuteMatch;
    }

    public static String getTodaysDate(String format)
    {
    	//SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"); 
    	Date date = new Date();
    	return new SimpleDateFormat(format).format(date);
    }
    
    public static String getCurrentTime()
    {
    	String currentTime = "";
    	try
    	{		
    		Date d = Calendar.getInstance().getTime(); // Current time
    		SimpleDateFormat sdf1 = new SimpleDateFormat("HH:mm:ss"); // Set your date format
    		currentTime = sdf1.format(d); // Get Date
    	}
    	catch(Throwable t)
    	{
    		Logger.log("Error in getCurrentTime()", "HealthDaemons.jsp", "HealthDaemons", t, Logger.CRITICAL);
    	}
    	return currentTime;
    }
    
    public static String getCurrentDate()
    {
    	String currentDate = "";
    	try
    	{
    		Date d = Calendar.getInstance().getTime(); // Current time
    		SimpleDateFormat sdf1 = new SimpleDateFormat("dd-MM-yyyy"); // Set your date format
    		currentDate = sdf1.format(d); // Get Date
    	}
    	catch(Exception e)
    	{
    		Logger.log("Error in getCurrentDate()", "HealthDaemons.jsp", "HealthDaemons", e, Logger.CRITICAL);
    	}	
    	return currentDate;
    }

    public static boolean isTimeWith_in_Interval(String valueToCheck, String startTime, String endTime) 
    {
    	boolean isBetween = false;
    	try 
    	{
    		Date time1 = new SimpleDateFormat("HH:mm:ss").parse(startTime);

    		Date time2 = new SimpleDateFormat("HH:mm:ss").parse(endTime);

    		Date d = new SimpleDateFormat("HH:mm:ss").parse(valueToCheck);

    		//if (time1.equals(d) && time2.after(d))
    		if((time1.equals(d) || time1.before(d)) && time2.after(d))
    		{
    			isBetween = true;
    		}
    	} 
    	catch(Throwable t)
    	{
    		Logger.log("Error in isTimeWith_in_Interval()", "HealthDaemons.jsp", "HealthDaemons", t, Logger.CRITICAL);
    	}
    	return isBetween;
    }
}
