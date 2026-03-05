package com.demo;

public class IFSCTest {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		String action = "", productType = "", ifscCode = "", bankCode = "", branchCode = "", bankName = "", branchName = "", cityName = "", address = "",
				micrCode = "", district = "", state = "", std = "", dateAndTime = "";
		
		String txtValue = "MODIFY|NEFT|ALLA0210878|ALLA|ALLA001|ALLAHABAD BANK|MONARA|SATNA|ALLAHABAD BANK,VILL&PO DHERA DISTT REWA|NA|SATNA|MADHYA PRADESH|20230602122345";
		
		try 
		{
			action	 		= txtValue.split("\\|")[0];		
			productType		= txtValue.split("\\|")[1];
			ifscCode	 	= txtValue.split("\\|")[2];
			bankCode		= txtValue.split("\\|")[3];
			branchCode		= txtValue.split("\\|")[4];
			bankName		= txtValue.split("\\|")[5];
			branchName	 	= txtValue.split("\\|")[6];
			cityName	    = txtValue.split("\\|")[7];
			address	        = txtValue.split("\\|")[8];
			micrCode	    = txtValue.split("\\|")[9];
			district		= txtValue.split("\\|")[10];
			state			= txtValue.split("\\|")[11];
			std			 	= txtValue.split("\\|")[12];
			dateAndTime		= txtValue.split("\\|")[13];
			
		} 
		catch(Throwable t)
		{
			t.printStackTrace();
		}
		
		System.out.println("action :"+action+": productType :"+productType+": ifscCode :"+ifscCode+": bankCode :"+bankCode+":branchCode :"+branchCode+
				": bankName :"+bankName+"branchName :"+branchName+": cityName :"+cityName+": address :"+address+": micrCode :"+micrCode
				+": district :"+district+": state :"+state+": std :"+std+": dateAndTime :"+dateAndTime);
	}

}
