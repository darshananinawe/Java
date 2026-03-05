package com.demo;

import java.util.ArrayList;

public class Snippet {
	
	 public static void main(String[] args) 
		{
			ArrayList abc = new ArrayList();
			String [] tm = new String[2];
			tm[0] = "a";
			tm[1] = "b";
			
			abc.add(tm);
			abc.add(tm);
			abc.add(tm);
			abc.add(tm);
			
			Object obj = abc;
			System.out.println("obj cls : "+obj.getClass());
			
			for(int i=0; i<abc.size(); i++)
			{
				Object o = abc.get(i);
				//System.out.println(o.getClass());
				String[] temp = new String[100];
				if(o instanceof String[])
				{
					 temp = (String[])abc.get(i);
					 System.out.println("inside: ");
				}
					//System.out.println("String array : "+(String[])abc.get(i));
				
				for (int j = 0; j < temp.length; j++) {
					System.out.println("String array  2: "+temp[j]);
				}
				
				
				//System.out.println(abc.get(i));
			}
		}
}

