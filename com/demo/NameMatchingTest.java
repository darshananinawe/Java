package com.demo;

import com.api.remitGuru.component.util.NameMatch;

public class NameMatchingTest {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		String sfirstname = "MINESHKUMAR", sLastname = "SHAH", dfirstname = "MINESHKUMAR  ASHWINKUMAR", dLastname =  "SHAH", sName = "",dName = "";
		
		sName = sfirstname+" "+sLastname;
		dName = dfirstname+" "+dLastname;
		
		//sName = sName.replaceAll("  ", " ");
		//dName = dName.replaceAll("  ", " ");
		
		System.out.println("sName :"+sName);
		System.out.println("dName :"+dName);
		System.out.println("getmaxpercent :"+NameMatch.getMaxPercentMatch(sName,dName));
		
	}
	
	public static int getMaxPercentMatch(String custName, String sanctionName)
	{
		int removingmiddlenamepercent = 0;
		int removingmiddlenamepercent2 = 0;
		int nameswappercent = 0;
		int nameswappercent2 = 0;
		int asispercent = 0;
		String match = null;
		String tempName2 = "";
		NameMatch nm = new NameMatch();

		if(sanctionName != null && !sanctionName.equals(""))
		{
			sanctionName = sanctionName.replaceAll(",", "").replaceAll("\\.", "").trim();

			String tempNameSplit[] = sanctionName.split(" ");
			String tempNameSplit2[] = custName.split(" ");
			String tempName = sanctionName;
			String tempNamecustname = custName;
			
			tempName2 = sanctionName;
			tempName = tempName.replaceAll("  ", " ");
			tempNamecustname = tempName2.replaceAll("  ", " ");
			asispercent = (int) (nm.similarity(custName, tempName) * 100);

			if (asispercent < 100)
			{
				if (tempNameSplit.length > 2)
				{
					tempName = (tempNameSplit[0] + tempNameSplit[2]).replaceAll("  ", " ");

					if (tempNameSplit.length > 3)
						tempName = (tempNameSplit[0] + tempNameSplit[2] + tempNameSplit[3]).replaceAll("  ", " ");

					removingmiddlenamepercent = (int) (nm.similarity(custName, tempName) * 100);
				}

				if (removingmiddlenamepercent < 100)
				{
					if (tempNameSplit2.length > 2)
					{
						tempNamecustname = (tempNameSplit2[0] + tempNameSplit2[2]).replaceAll("  ", " ");
						if (tempNameSplit2.length > 3)
							tempNamecustname = (tempNameSplit2[0] + tempNameSplit2[2] + tempNameSplit2[3]).replaceAll("  ", " ");

						removingmiddlenamepercent2 = (int) (nm.similarity(tempNamecustname, sanctionName) * 100);
						if (removingmiddlenamepercent2 > removingmiddlenamepercent)
							removingmiddlenamepercent = removingmiddlenamepercent2;
					}
				}

				if (tempNameSplit.length > 1)
				{
					if (tempNameSplit.length == 2)
						tempName = (tempNameSplit[1] + tempNameSplit[0]).replaceAll("  ", " ");
					else if (tempNameSplit.length == 3)
						tempName = (tempNameSplit[2] + tempNameSplit[1] + tempNameSplit[0]).replaceAll("  ", " ");
					else if (tempNameSplit.length > 3)
						tempName = (tempNameSplit[3] + tempNameSplit[1] + tempNameSplit[2] + tempNameSplit[0]).replaceAll("  ", " ");

					nameswappercent = (int) (nm.similarity(custName, tempName) * 100);
				}
				if (nameswappercent < 100)
				{
					if (tempNameSplit2.length > 1)
					{
						if (tempNameSplit2.length == 2)
							tempNamecustname = (tempNameSplit2[1] + tempNameSplit2[0]).replaceAll("  ", " ");
						else if (tempNameSplit2.length == 3)
							tempNamecustname = (tempNameSplit2[2] + tempNameSplit2[1] + tempNameSplit2[0]).replaceAll("  ", " ");
						else if (tempNameSplit2.length > 3)
							tempNamecustname = (tempNameSplit2[3] + tempNameSplit2[1] + tempNameSplit2[2] + tempNameSplit2[0]).replaceAll("  ", " ");

						nameswappercent2 = (int) (nm.similarity(tempNamecustname, sanctionName) * 100);
						if (nameswappercent2 > nameswappercent)
							nameswappercent = nameswappercent2;
					}
				}
			}
		}
		
		return Math.max(Math.max(Math.max(Math.max(asispercent, nameswappercent), nameswappercent2), removingmiddlenamepercent), removingmiddlenamepercent2); 
	}
	
	private static String getMatchedName(String sName,String beneFirstName,String beneLastName)
	{
		String[] nameKeyword = {" JT "," JT1 "," JT2 "," JT3 "," JT4 "," JT5 "," JT6 "," (JT) "," (JT1) "," (JT2) "," (JT3) "," (JT4) ",
				" (JT5) "," (JT6) "}; 
		String benename = "";
		for (int i = 0; i < nameKeyword.length; i++) {
			
			if((sName).indexOf(nameKeyword[i]) > -1)
			{
				String[] name = new String [5];
				
				name =sName.split(nameKeyword[i]);
				
				System.out.println(" loop 1 :"+name[0]+ ":"+  "loop 2 :"+name[1]);
				
				if(!"".equals(name[0]) && !"".equals(name[1]))
				{
					if(name[0].toUpperCase().indexOf(beneFirstName.toUpperCase()) > -1 && name[0].toUpperCase().indexOf(beneLastName.toUpperCase()) > -1 )
					{
						System.out.println("name match 1");
						benename  = beneFirstName +" "+beneLastName;
						break;
					}
					else if(name[1].toUpperCase().indexOf(beneFirstName.toUpperCase()) > -1 && name[1].toUpperCase().indexOf(beneLastName.toUpperCase()) > -1 )
					{
						System.out.println("name match 2");
						benename  = beneFirstName +" "+beneLastName;
						break;
					}
				}
			}
		}
		return benename;
	}

	private static String getSplittedName(String sName)
	{
		String name = "", nameKeyword = "", beneFirstName = "", beneMiddleName = "", beneLastName = "";
		
		
		if(sName.indexOf(nameKeyword) > -1)
		{
			String temp[] = sName.split(nameKeyword,-1);
			
			System.out.println("sname :"+sName.split(nameKeyword,-1));
			
			if(temp.length == 3)
			{
				beneFirstName = temp[0]+"~";
				beneMiddleName = temp[1]+"~";
				beneLastName = temp[2]+"~";
				
				name = "~"+beneFirstName+" "+beneMiddleName+"~"+beneLastName;
				
			}
			else if(temp.length == 2)
			{
				beneFirstName = temp[0]+"~";
				beneLastName = temp[1]+"~";
				name = "~"+beneFirstName+" "+"~"+beneLastName;
			}
			else
			{
				beneFirstName = temp[0]+"~";
				name = "~"+beneFirstName;
			}
		}
		else
		{
			beneFirstName = sName;
			name = "~"+beneFirstName;
		}
		
		return name;
	}
}
