package com.demo;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

public class MPINDemo {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		int  i =740316;
		String fileCreationDate ="2022-01-10 14:11:22.180";
		//System.out.println("valid :"+validateMPINOTP1("","",i));
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		SimpleDateFormat sdf1 = new SimpleDateFormat("yyMMdd");
		Date date2 = null;
		try 
		{
			date2 = sdf.parse(fileCreationDate);
		}
		catch(Throwable t)
		{
			//Logger.log("Error while parsing date", "groupCollectionTransferFilesListInter.jsp", "groupCollectionTransferFilesListInter", t, Logger.CRITICAL);
		}
		
	    fileCreationDate = sdf1.format(date2);
	    System.out.println("fileCreationDate :"+fileCreationDate);

	}
	
	public static  boolean validateMPINOTP1(String txtboxName, String displayName,int value)
    {
        boolean flag = true;
        Set<Integer> set = new HashSet<>();
     
        try
        {
            //checkIntegerValue(txtboxName, displayName, ""+value);
            //checkIsPositive(txtboxName, displayName, ""+value);
          
            String temp = Integer.toString(value);
         
            if(temp.length() != 6)
            {      
                //addErrorMessage(txtboxName, "MPIN OTP length should be 6 digit", "context", displayName, value);
                flag = false;
                return false;
                //flag = false;
            }
         
            int[] numbers = new int[temp.length()];
            for (int i = 0; i < temp.length(); i++) {
             
                numbers[i] = temp.charAt(i) - '0';            
            
                if(!set.add(numbers[i])){
                    flag = false;
                    return false;
                    //flag = false;
                }             
            }    
         
            int ascending = 0;
            for(int j = 0; j< numbers.length - 1 ; j++)
            {             
                if(numbers[j]+1 == numbers[j+1]){
                    ascending++;
                }else{
                    ascending = 0;
                }
                if(ascending == 2)
                {
                    //ascendinaddErrorMessage(txtboxName, "MPIN OTP value should not be incremental", "context", displayName, value);
                    flag = false;
                    return false;
                    //flag = false;
                }
            }         
         
            //if(!flag) {
                if(flag) {
                ascending = 0;
                for(int j = numbers.length - 1 ; j > 0  ; j--) {                  
                    if(numbers[j]+1 == numbers[j-1]){
                        ascending++;
                    }else{
                        ascending = 0;
                    }
                    if(ascending == 2)
                    {
                        //addErrorMessage(txtboxName, "MPIN OTP value should not be decremental", "context", displayName, value);
                        flag = false;
                        return false;
                        //flag = false;
                    }
                }           
            }     
        }
        catch(Exception e)
        {
            flag = false;
            //return false;
            //flag = false;
        }     
        return true;
    }

}
