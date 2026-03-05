package com.demo;

import java.util.HashMap;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.NameMatch;

public class CDCINameMatch {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		HashMap<String, String> map = new HashMap<String, String>();
		map.put("customerName", "~NAUSHAD~ ~ALAM~");
		map.put("accountName", "~NAUSHAD~ ~ALAM~");
		
		boolean nameMatchFlag = true;
		
		String firstName = "~"+"NAUSHAD"+"~";
		String lastName = "~"+"ALAM"+"~";
		if(!(((map.get("customerName").toUpperCase()).indexOf(firstName.toUpperCase()) > -1 && (map.get("customerName").toUpperCase()).indexOf(lastName.toUpperCase()) > -1)||
				((map.get("accountName").toUpperCase()).indexOf(firstName.toUpperCase()) > -1 && (map.get("accountName").toUpperCase()).indexOf(lastName.toUpperCase()) > -1)||
				((map.get("jHName1").toUpperCase()).indexOf(firstName.toUpperCase()) > -1 && (map.get("jHName1").toUpperCase()).indexOf(lastName.toUpperCase()) > -1)||
				((map.get("jHName2").toUpperCase()).indexOf(firstName.toUpperCase()) > -1 && (map.get("jHName2").toUpperCase()).indexOf(lastName.toUpperCase()) > -1)||
				((map.get("jHName3").toUpperCase()).indexOf(firstName.toUpperCase()) > -1 && (map.get("jHName3").toUpperCase()).indexOf(lastName.toUpperCase()) > -1)||
				((map.get("jHName4").toUpperCase()).indexOf(firstName.toUpperCase()) > -1 && (map.get("jHName4").toUpperCase()).indexOf(lastName.toUpperCase()) > -1)))
		{
			 nameMatchFlag = false;
		}
		
		
		String customerResName = "SAI KADAM  TRUPTI KADAM";
		double matchPercent 	= 0.0;
		String custName = getMatchedName(customerResName,"SAI KADAM","TRUPTI KADAM","IUK");
		
		System.out.println("custName :"+custName);
		//System.out.println("nameMatchFlag :"+nameMatchFlag);
		matchPercent = NameMatch.getMaxPercentMatch((custName), ("SAI KADAM" + " " + "TRUPTI KADAM"));
		//matchedName = custName;
		
		System.out.println("matchPercent :"+matchPercent);
	}
	
	public static String getMatchedName(String sName,String beneFirstName,String beneLastName,String groupId)
	{
		String[] nameKeyword = {" JT "," JT1 "," JT2 "," JT3 "," JT4 "," JT5 "," JT6 "," (JT) "," (JT1) "," (JT2) "," (JT3) "," (JT4) ",
				" (JT5) "," (JT6) "}; 
		String benename = "";
		
		System.out.println("first call"+"beneFirstName :"+beneFirstName+":"+beneLastName);
		for (int i = 0; i < nameKeyword.length; i++) {
			
			if((sName).indexOf(nameKeyword[i]) > -1)
			{
				System.out.println("inside");
				String[] name = new String [5];
				
				name =sName.split(nameKeyword[i]);

				Logger.log(" loop 1 :"+name[0]+ ":"+  "loop 2 :"+name[1], "API_Integrations.java", "Receiver", null, Logger.INFO, groupId);
				
				if(!"".equals(name[0]) && !"".equals(name[1]))
				{
					if(name[0].toUpperCase().indexOf(beneFirstName.toUpperCase()) > -1 && name[0].toUpperCase().indexOf(beneLastName.toUpperCase()) > -1 )
					{
						//System.out.println("name match 1");
						benename  = beneFirstName +" "+beneLastName;
						
						Logger.log("name match 1 :"+benename, "API_Integrations.java", "Receiver", null, Logger.INFO, groupId);
						break;
					}
					else if(name[1].toUpperCase().indexOf(beneFirstName.toUpperCase()) > -1 && name[1].toUpperCase().indexOf(beneLastName.toUpperCase()) > -1 )
					{
						
						//System.out.println("name match 2");
						benename  = beneFirstName +" "+beneLastName;
						
						Logger.log("name match 2 :"+benename, "API_Integrations.java", "Receiver", null, Logger.INFO, groupId);
						break;
					}
				}
			}
			else
				benename = beneFirstName +" "+beneLastName;
			
		}
		return benename;
	}

}
