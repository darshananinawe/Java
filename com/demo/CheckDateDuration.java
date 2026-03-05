package com.demo;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class CheckDateDuration {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		Date startDate = null;
		Date endDate = null;
		try {
			startDate = new SimpleDateFormat("yyyy-MM-dd HH:MM:SS.sss").parse("2021-07-01 19:53:08.430");
			endDate   = new SimpleDateFormat("yyyy-MM-dd HH:MM:SS.sss").parse("2021-07-01 22:53:08.430");
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		long duration = endDate.getTime() - startDate.getTime();
		
		System.out.println("second :"+(TimeUnit.MILLISECONDS.toSeconds(duration)));
		System.out.println("minute :"+(TimeUnit.MILLISECONDS.toMinutes(duration)));
		System.out.println("hour :"+(TimeUnit.MILLISECONDS.toHours(duration)));
		
		
	}

}
