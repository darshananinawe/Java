package com.demo;

import java.util.HashSet;
import java.util.Set;

import com.api.remitGuru.component.util.NameMatch;

public class DemoNameMatch {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		int i = 111111 ;
		
		//System.out.println("valid mpin :"+validateMPINOTP1("","",i));
		
		String senderFirstName = "DARSHANA" ,senderLastName ="NINAWE" ,firstName  = "darshanann",lastname = "ninawe",relationship = "", recvtype ="";
		if(!(senderFirstName.equalsIgnoreCase(firstName) || senderFirstName.equalsIgnoreCase(lastname)) || !(senderLastName.equalsIgnoreCase(firstName) || senderLastName.equalsIgnoreCase(lastname)))
		{						
			double matchPercentage = 66;

			double matchPercent = 0.0;

			if(matchPercentage <= 100)
			{
				matchPercent = NameMatch.getMaxPercentMatch((senderFirstName + " " + senderLastName), (firstName + " " + lastname));
				
				System.out.println(matchPercent);
				
				if(matchPercent < matchPercentage)
			 	{
					relationship = "IND";
			 	}
				else 
				{
					relationship = "SELF";
					recvtype = "SELF";
				}
			}
			else
			{
				relationship = "IND";
			}
		}
		else
		{
			relationship = "SELF";
			recvtype = "SELF";
		}

		System.out.println("relationship :"+relationship);
		System.out.println("recvtype :"+recvtype);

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
