package com.demo;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.api.remitGuru.web.controller.SiteValidations;

public class TestPSWD {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		Map<String, String> map = new HashMap<String, String>();
		String pswd = "Password@1@#$!";
		
		Pattern p = Pattern.compile("(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9\\s]).");
		
		Matcher m = p.matcher(pswd);

		if (!m.find())
		{
			//addErrorMessage(txtboxName,"constraint.Password.violated", "context", displayName, value);
			System.out.println("constraint.Password.violated");
			//return false;
		}
		
		//below regex captures any 2 consecutive special characters entered
		Pattern p1 =  Pattern.compile("[^A-Za-z0-9][^A-Za-z0-9!\\$@#]");
		Matcher m1 = p1.matcher(pswd);
		if(m1.find()) 
		{
			map.put("context", "pswd");
			//map.put("expression", "[@#\\$%^&+=]");				
			map.put("expression", "@#\\$!");				
			//addErrorMessage("pswd", "constraint.SpecialCharacterAllowed.violated", map, value);
			map = null;
			
			System.out.println("constraint.SpecialCharacterAllowed");
			//return false;				
		}
		
		SiteValidations siteValidation = new SiteValidations();	
		
		//boolean flag = siteValidation.checkValidPassword("password", "password",pswd);
	
		//System.out.println("flag : "+flag);
	}
	

}
