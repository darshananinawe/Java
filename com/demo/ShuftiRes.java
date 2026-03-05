package com.demo;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.RGUtil;

public class ShuftiRes {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		String apiRes = "{\"reference\":\"a27a8434-8cff-4644-9c6c-89aeb466b748\",\"event\":\"verification.accepted\",\"country\":\"CA\",\"proofs\":{\"document\":{\"proof\":\"https:\\/\\/ns.shuftipro.com\\/api\\/pea\\/f5d7f8c9baa9abf8e0288ab829174f6f50c60cfb\",\"additional_proof\":\"https:\\/\\/ns.shuftipro.com\\/api\\/pea\\/4b724f7108af7280eae73bba26e960ccca629924\"},\"access_token\":\"3a58e67ddec2f50f0936ff836a9f224c14ff23488862eeda4025f29e5989af8f\",\"face\":{\"proof\":\"https:\\/\\/ns.shuftipro.com\\/api\\/pea\\/6d0c3f6129aec43260f9ad982c15425c86268e51\"}},\"verification_data\":{\"document\":{\"name\":{\"first_name\":\"SACHIN\",\"last_name\":\"ANNE\"},\"dob\":\"1982-08-25\",\"expiry_date\":\"2024-08-25\",\"issue_date\":\"2022-07-11\",\"document_number\":\"164985756\",\"selected_type\":[\"driving_license\"],\"supported_types\":[\"driving_license\"],\"face_match_confidence\":69}},\"verification_result\":{\"face\":1,\"document\":{\"document\":1,\"document_visibility\":1,\"document_must_not_be_expired\":1,\"document_proof\":1,\"selected_type\":1,\"document_country\":1,\"face_on_document_matched\":1,\"name\":1,\"dob\":1,\"issue_date\":1,\"expiry_date\":1,\"document_number\":1}},\"info\":{\"agent\":{\"is_desktop\":true,\"is_phone\":false,\"device_name\":\"Macintosh\",\"browser_name\":\"Chrome 114.0.0.0\",\"platform_name\":\"Mac OS 10.15.7\"},\"geolocation\":{\"host\":\"\",\"ip\":\"70.77.148.73\",\"rdns\":\"70.77.148.73\",\"asn\":\"6327\",\"isp\":\"Shaw Communications Inc.\",\"country_name\":\"Canada\",\"country_code\":\"CA\",\"region_name\":\"Alberta\",\"region_code\":\"AB\",\"city\":\"Calgary\",\"postal_code\":\"T2Y 4K4\",\"continent_name\":\"North America\",\"continent_code\":\"NA\",\"latitude\":\"50.897968292236\",\"longitude\":\"-114.06873321533\",\"metro_code\":\"\",\"timezone\":\"America\\/Edmonton\",\"ip_type\":\"ipv4\",\"capital\":\"Ottawa\",\"currency\":\"CAD\"}},\"additional_data\":{\"document\":{\"proof\":{\"code\":\"595,475,895,550\",\"face\":\"169,192,378,430\",\"dob\":\"1982-08-25\",\"height\":\"170 cm\",\"expiry_date\":\"2024-08-25\",\"issue_date\":\"2022-07-11\",\"weight\":\"75 kg\",\"document_number\":\"164985756\",\"eyes_color\":\"Bro\",\"endorsements\":\"None\",\"address\":\"1349 Shawnee Rd SW Calgary AB T2Y 2V4\",\"hair_color\":\"Bro\",\"full_name\":\"ANNE Sachin Kumar\",\"document_type\":\"DRIVER'S LICENCE\",\"license_category\":\"5\",\"signature\":\"245,414,311,484\",\"gender\":\"M\",\"state\":\"Alberta\",\"document_country\":\"Canada\",\"document_country_code\":\"CA\",\"document_official_name\":\"Alberta driver's license v2\",\"first_name\":\"Sachin Kumar\",\"last_name\":\"ANNE\",\"document_state_code\":\"AB\"}}}}";
		
		String priIssueCountry = "",secIssueCountry = "",docCountryCode1 = "",docCountryCode2 = "",docNumber1 = "",docNumber2= "",verifyType = "ON_1",selectedcountryCode1 = "",selectedCountryCode2 = "",issue_date1 = "",issue_date2 = "",expiry_date1 = "",expiry_date2 = "", province1 = "", province2 = "", country1 = "", country2 = "";
		
		JSONObject jsonResStatusObject = null;
		try 
		{
			jsonResStatusObject = new JSONObject(apiRes);
			JSONObject jsonResChildObject = (JSONObject)jsonResStatusObject.get("additional_data");
			
			try 
			{	
				JSONObject document1 = (JSONObject)jsonResChildObject.get("document");
				JSONObject proof1 = (JSONObject)document1.get("proof");
				
				docCountryCode1 = (String)(proof1.get("document_country_code") == null ? "" : proof1.get("document_country_code"));
				docNumber1 = (String)(proof1.get("document_number") == null ? "" : proof1.get("document_number"));
				
				try
				{
					if(proof1.has("issue_date"))
						issue_date1 = (String)(proof1.get("issue_date") == null ? "" : proof1.get("issue_date"));
				} 
				catch (Exception e) 
				{
					e.printStackTrace();
					//Logger.log("Error while json converting apiRes : " + resData, "API_Verifications.java", "Verifications", e, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				expiry_date1 = (String)(proof1.get("expiry_date") == null ? "" : proof1.get("expiry_date"));
				country1 = (String)(proof1.get("document_country") == null ? "" : proof1.get("document_country"));
				
				if(proof1.has("document_state_code"))
					province1 = (String)(proof1.get("document_state_code") == null ? "" : proof1.get("document_state_code"));
			}
			catch (Throwable t) 
			{
				t.printStackTrace();
				//Logger.log("Error in reading document 1 details :", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if("ON_2".equals(verifyType) || "ON_OFF_2".equals(verifyType))
			{
				try
				{
					JSONObject document2 = (JSONObject)jsonResChildObject.get("document_two");
					JSONObject proof2 = (JSONObject)document2.get("proof");
			
					docCountryCode2 = (String)(proof2.get("document_country_code") == null ? "" : proof2.get("document_country_code"));
					docNumber2 = (String)(proof2.get("document_number") == null ? "" : proof2.get("document_number"));
					expiry_date2 = (String)(proof2.get("expiry_date") == null ? "" : proof2.get("expiry_date"));
					country2 = (String)(proof2.get("document_country") == null ? "" : proof2.get("document_country"));
					if(proof2.has("province"))
						province2 = (String)(proof2.get("province") == null ? "" : proof2.get("province"));
				
				}
				catch (Throwable t) 
				{
					t.printStackTrace();
					//Logger.log("Error in reading document 2 details :", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
		}
		catch (Throwable t) 
		{
			t.printStackTrace();
			//Logger.log("Error in ShuftiProStatusIntegration ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		
		System.out.println("after additional data issue_date1 :"+issue_date1+": expiry_date1 :"+expiry_date1+": issue_date2 :"+issue_date2+": expiry_date2 :"+expiry_date2);
		
		// get date from verification_data if document two data not found
		if("ON_2".equals(verifyType) || "ON_OFF_2".equals(verifyType))
		{
			if(null == docCountryCode2 || "".equals(docCountryCode2) || null == docNumber2 || "".equals(docNumber2))
			{
				JSONObject jsonRes1StatusObject = null;
				try 
				{
					jsonRes1StatusObject = new JSONObject(apiRes);
					
					JSONObject jsonResChildObject = (JSONObject)jsonRes1StatusObject.get("verification_data");
					
					JSONObject document2 = (JSONObject)jsonResChildObject.get("document_two");
			
					docNumber2 = (String)(document2.get("document_number") == null ? "" : document2.get("document_number"));
					
				}
				catch (Throwable t) 
				{
					t.printStackTrace();
					//Logger.log("Error in ShuftiProStatusIntegration ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL, requestDto.getGroupId());
				}
				// set docCountryCode2 to canada as default
				docCountryCode2 = "CA";
			}
		}
		
		System.out.println("shuptifpro data : verifyType : " + verifyType+ " selectedcountryCode1 : "+selectedcountryCode1 + " selectedcountryCode2 : "+selectedCountryCode2);

		JSONObject jsonResObject = null;
		
		try 
		{
			jsonResObject = new JSONObject(apiRes);
			
			JSONObject jsonResChildObject1 = (JSONObject)jsonResObject.get("verification_data");

			JSONObject veriDocument1 = (JSONObject)jsonResChildObject1.get("document");
			
			try
			{
				if("".equals(issue_date1))
				{
					if(veriDocument1.has("issue_date"))
						issue_date1 = (String)(veriDocument1.get("issue_date") == null ? "" : veriDocument1.get("issue_date"));
				}
			} 
			catch (Exception e) 
			{
				e.printStackTrace();
				//Logger.log("Error while json converting apiRes : " + resData, "API_Verifications.java", "Verifications", e, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if("".equals(expiry_date1))
			{
				expiry_date1 = (String)(veriDocument1.get("expiry_date") == null ? "" : veriDocument1.get("expiry_date"));
			}

			JSONArray docType1 =	(JSONArray) veriDocument1.get("selected_type");
			
			JSONArray docType2 = null;
			
			if("ON_2".equals(verifyType) || "ON_OFF_2".equals(verifyType))
			{
				try
				{
					JSONObject veriDocument2 = (JSONObject)jsonResChildObject1.get("document_two");
					
					try
					{
						if("".equals(issue_date2))
						{
							issue_date2 = (String)(veriDocument2.get("issue_date") == null ? "" : veriDocument2.get("issue_date"));
						}
					} 
					catch (Exception e) 
					{
						e.printStackTrace();
						//Logger.log("Error while json converting apiRes issue_date : " + veriDocument2, "API_Verifications.java", "Verifications", e, Logger.CRITICAL, requestDto.getGroupId());
					}
					
					if("".equals(expiry_date2))
					{
						expiry_date2 = (String)(veriDocument2.get("expiry_date") == null ? "" : veriDocument2.get("expiry_date"));
					}
					
					try
					{
						docType2 =	(JSONArray) veriDocument2.get("selected_type");
					} 
					catch (Exception e) 
					{
						e.printStackTrace();
						//Logger.log("Error while json converting veriDocument2 - selected_type: " + veriDocument2, "API_Verifications.java", "Verifications", e, Logger.CRITICAL, requestDto.getGroupId());
					}
					
				} 
				catch (Exception e) 
				{
					e.printStackTrace();
					//Logger.log("Error while json converting apiRes - document_two: " + jsonResChildObject1, "API_Verifications.java", "Verifications", e, Logger.CRITICAL, requestDto.getGroupId());
				}
				
			}
			
			System.out.println("after Verification data issue_date1 :"+issue_date1+": expiry_date1 :"+expiry_date1+": issue_date2 :"+issue_date2+": expiry_date2 :"+expiry_date2);
		
			
			if(!"".equals(issue_date1))
			{
				DateFormat sdf  = new SimpleDateFormat("yyyy-MM-dd");
				DateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
	
				try 
				{
					Date date = sdf.parse(issue_date1);
					issue_date1 = sdf1.format(date);
				}
				catch(Throwable t)
				{
					t.printStackTrace();
					//Logger.log(" Error while calling parsing  issue_date1 : " + t +":issue_date1:"+issue_date1, "API_Verifications.java", "Verifications", t, Logger.CRITICAL,requestDto.getGroupId());
					issue_date1 = "";
				}
			}
			
			if(!"".equals(issue_date2))
			{
				DateFormat sdf  = new SimpleDateFormat("yyyy-MM-dd");
				DateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
	
				try 
				{
					Date date = sdf.parse(issue_date2);
					issue_date2 = sdf1.format(date);
				}
				catch(Throwable t)
				{
					t.printStackTrace();
					//Logger.log(" Error while calling parsing  issue_date2 : " + t +":issue_date2:"+issue_date2,  "API_Verifications.java", "Verifications", t, Logger.CRITICAL,requestDto.getGroupId());
					issue_date2 = "";
				}
			}
			

			System.out.println("issue_date1 :"+issue_date1+": expiry_date1 :"+expiry_date1+": issue_date2 :"+issue_date2+": expiry_date2 :"+expiry_date2+":docNumber1:"+docNumber1);
			
			
			String docCode1 = "",docCode2 = "";
			
			if("passport".contains(docType1.optString(0)))
			{
				if("Canada".equalsIgnoreCase(country1))
					docCode1 = "P0002R";
				else
					docCode1 = "P0056R";
			}
			else if("driving_license".contains(docType1.optString(0)))
			{
				docCode1 = "P0001R";
			}
			else if("id_card".contains(docType1.optString(0)))
			{
				docCode1 = "P0036R";
			}
			else
			{
				docCode1 = "OTHR";
			}
			System.out.println(docType2);
			if(null != docType2)
			{
				if("driving_license".contains(docType2.optString(0)))
				{
					docCode2 = "S0033R";
				}
				else if("work_permit".contains(docType2.optString(0)))
				{
					docCode2 = "S0019R";
				}
				else if("study_permit".contains(docType2.optString(0)))
				{
					docCode2 = "S0019R";
				}
				else if("copr_permit".contains(docType2.optString(0)))
				{
					docCode2 = "S0020R";
				}
				else if("id_card".contains(docType2.optString(0)))
				{
					docCode2 = "S0036R";
				}
				else if("PR Card".contains(docType2.optString(0)))
				{
					docCode1 = "S0036R";
				}
				else
				{
					docCode2 = "OTHR";
				}
			}

			//to be implemented -- P0023R	CIC Form IMM1442 | P0024R	CIC Form IMM5292
			
			if("".equals(issue_date1))
			{
				issue_date1 = RGUtil.getFomattedDate("yyyy-MM-dd", new Date());
			}
			
			if("".equals(issue_date2))
			{
				issue_date2 = RGUtil.getFomattedDate("yyyy-MM-dd", new Date());
			}
			
			if(!"".equals(province1))
				priIssueCountry = province1+" "+country1;
			else
				priIssueCountry = country1;
			
			if(!"".equals(province2))
				secIssueCountry = province2+" "+country2;
			else
				secIssueCountry = country2;
			
			int updDocResult = -1;
			
			ArrayList usrData = new ArrayList();
			
			usrData.add("ICA");
			usrData.add("1234567");
			usrData.add(docCode1);
			usrData.add(docNumber1);
			usrData.add(issue_date1 == "" ? null : issue_date1);
			usrData.add(expiry_date1 == "" ? null : expiry_date1);
			usrData.add(priIssueCountry);
			usrData.add(docCode2);
			usrData.add(docNumber2);
			usrData.add(issue_date2 == "" ? null : issue_date2);
			usrData.add(expiry_date2 == "" ? null : expiry_date2);
			usrData.add(secIssueCountry);
			
			if(("passport".contains(docType1.optString(0))))
			{
				usrData.add("");
				usrData.add(docNumber1);
				usrData.add(priIssueCountry);
				usrData.add(expiry_date1 == "" ? null : expiry_date1);
				usrData.add(issue_date1 == "" ? null : issue_date1);
			}
			else if(( null != docType2 && "Foreign Passport".contains(docType2.optString(0))))
			{
				usrData.add("");
				usrData.add(docNumber2);
				usrData.add(secIssueCountry);
				usrData.add(expiry_date2 == "" ? null : expiry_date2);
				usrData.add(issue_date2 == "" ? null : issue_date2);
			}
			else
			{
				usrData.add("");
				usrData.add(null);
				usrData.add("");
				usrData.add("");
				usrData.add("");
			}
			
			 System.out.println("usrData :"+usrData);
		}
		catch (Throwable t) 
		{
			t.printStackTrace();
		}
		
		  
		
		
		//System.out.println("issue_date1 : " + issue_date1+" expiry_date1 : " + expiry_date1+" issue_date2 : " + issue_date2+" expiry_date2 : " + expiry_date2);

		//System.out.println("shuptifpro data : docCountryCode1 : " + docCountryCode1+ " docNumber1 : "+docNumber1+ " docCountryCode2 : "+docCountryCode2+ " docNumber2 : "+docNumber2 );
		
	}

}
