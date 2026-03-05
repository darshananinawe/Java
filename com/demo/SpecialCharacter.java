package com.demo;

public class SpecialCharacter {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		//System.out.println("charcter : "+removeSpecialCharacters("&quot;"));

	}
	
	public static String removeSpecialCharacters(String input) {
		input = input.trim();
		String resultString = input;

		if(!input.equals(""))
		{
			String validStr = " 0123456789abcdefghijklmnopqrstuvwxyz.ABCDEFGHIJKLMNOPQRSTUVWXYZ,-_/()";
			int strLen = input.length();		
			char charArray[] = input.toCharArray();
			
			for(int i=0;i<strLen;i++) 
			{				
				if((validStr.indexOf(charArray[i]))== -1)
				{
					input = input.replace(charArray[i],' ');
				}
			}
		}
		
		try {
			input = input.trim();
			input = input.replaceAll("[\n\r\t()/.]", " ");
			input = input.replaceAll("[$&+;:=?@#|-]", " ");
			input = input.replaceAll(",", " ");
			resultString = input.replaceAll("   ", " ").replaceAll("  ", " ").trim();
		} catch (Throwable t) {
			resultString = input;
			t.printStackTrace();
			//Logger.log("Some error occured while removing special character : ", "groupDisbursementTextFileDownloadsPrimeBank.jsp","groupDisbursementTextFileDownloadsPrimeBank", t, Logger.CRITICAL);
		}
		return resultString;
	}


}
