package com.api.remitGuru.webapi.validation.validator;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

import com.api.remitGuru.webapi.validation.constraints.IPAddress;

public class IPAddressValidator implements ConstraintValidator<IPAddress, CharSequence> {

	private static Pattern VALID_IPV4_PATTERN = null;
	private static Pattern VALID_IPV6_PATTERN1 = null;
	private static Pattern VALID_IPV6_PATTERN2 = null;
	private static Pattern VALID_IPV6_PATTERN3 = null;
	private static final String ipv4Pattern = "(([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.){3}([01]?\\d\\d?|2[0-4]\\d|25[0-5])";
	//Plain IPV6
	private static final String ipv6Pattern1 = "([0-9a-f]{1,4}:){7}([0-9a-f]){1,4}";
	//IPV6 embedded IPV4
	private static final String ipv6Pattern2 = "^((?:[0-9A-Fa-f]{1,4}(?::[0-9A-Fa-f]{1,4})*)?)::((?:[0-9A-Fa-f]{1,4}(?::[0-9A-Fa-f]{1,4})*)?)$";

	private static final String ipv6Pattern3 = "\\b(?:(?:[A-Fa-f0-9]{1,4}:){7}[A-Fa-f0-9]{1,4}|(?:[A-Fa-f0-9]{1,4}:){1,7}:|(?:[A-Fa-f0-9]{1,4}:){1,6}:[A-Fa-f0-9]{1,4}|(?:[A-Fa-f0-9]{1,4}:){1,5}(?::[A-Fa-f0-9]{1,4}){1,2}|(?:[A-Fa-f0-9]{1,4}:){1,4}(?::[A-Fa-f0-9]{1,4}){1,3}|(?:[A-Fa-f0-9]{1,4}:){1,3}(?::[A-Fa-f0-9]{1,4}){1,4}|(?:[A-Fa-f0-9]{1,4}:){1,2}(?::[A-Fa-f0-9]{1,4}){1,5}|[A-Fa-f0-9]{1,4}:(?:(?::[A-Fa-f0-9]{1,4}){1,6})|:(?:(?::[A-Fa-f0-9]{1,4}){1,7}|:))\\b";

	static {
		try {
			VALID_IPV4_PATTERN = Pattern.compile(ipv4Pattern, Pattern.CASE_INSENSITIVE);
			VALID_IPV6_PATTERN1 = Pattern.compile(ipv6Pattern1, Pattern.CASE_INSENSITIVE);
			VALID_IPV6_PATTERN2 = Pattern.compile(ipv6Pattern2, Pattern.CASE_INSENSITIVE);
			VALID_IPV6_PATTERN3 = Pattern.compile(ipv6Pattern3, Pattern.CASE_INSENSITIVE);
		} catch (PatternSyntaxException e) {
		}
	}

	@Override
	public boolean isValid(CharSequence charSequence, ConstraintValidatorContext context) {
		if (charSequence == null) {
			return false;
		}
		return validateIPAddress(charSequence.toString(), context);
	}

	private boolean validateIPAddress(String ipAddress, ConstraintValidatorContext context) {
		Matcher ipv4 = IPAddressValidator.VALID_IPV4_PATTERN.matcher(ipAddress);
		Matcher ipv6 = IPAddressValidator.VALID_IPV6_PATTERN1.matcher(ipAddress);
		Matcher ipv6_embedded_ipv4 = IPAddressValidator.VALID_IPV6_PATTERN2.matcher(ipAddress);
		Matcher ipv6_compressed = IPAddressValidator.VALID_IPV6_PATTERN3.matcher(ipAddress);
		if (ipv4.matches() || ipv6.matches() || ipv6_embedded_ipv4.matches() || ipv6_compressed.matches()) {
			return true;
		}
		return false;

	}

	@Override
	public void initialize(IPAddress arg0) {
		// TODO Auto-generated method stub

	}
}
