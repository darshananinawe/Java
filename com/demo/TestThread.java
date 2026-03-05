package com.demo;

import java.text.SimpleDateFormat;
import java.util.Date;

public class TestThread {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		String userList = "6941141172",groupId = "ICA";

		//recvVerfication.verifyReciever(userList, groupId);
		
		String startDate ="2022-08-30 19:25:59.393",lastSeenDate = "2022-08-30 19:26:15.757";
		
		System.out.println("diff  :"+calculateTimeDifference(startDate,lastSeenDate,  "yyyy-MM-dd hh:mm:ss.sss","IUK"));
		
		
	}
	
	public static int calculateTimeDifference(String startDate, String endDate, String format,String groupId)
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
	    	}
		}
		else
		{
			System.out.println("start or endDate is blank");
		}
		
		return result;
	}

}
