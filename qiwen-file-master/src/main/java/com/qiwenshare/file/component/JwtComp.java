package com.qiwenshare.file.component;

import com.alibaba.fastjson2.JSON;
import com.qiwenshare.common.util.math.CalculatorUtils;
import com.qiwenshare.file.config.jwt.JwtProperties;
import com.qiwenshare.file.service.SystemConfigService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.impl.DefaultClaims;
import org.apache.commons.codec.binary.Base64;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Date;
import java.util.Map;

@Component
public class JwtComp {

	@Resource
	JwtProperties jwtProperties;

	@Resource
	SystemConfigService systemConfigService;


	// 由字符串生成加密key
	private SecretKey generalKey() {
		byte[] encodedKey = Base64.decodeBase64(jwtProperties.getSecret());
        return new SecretKeySpec(encodedKey, 0, encodedKey.length, "AES");
	}

	// 获取 Token 有效期（小时），优先从数据库读取，否则使用配置文件默认值
	private long getTokenExpirationHours() {
		try {
			String expirationHours = systemConfigService.getConfigValue("system", "tokenExpirationHours");
			if (expirationHours != null && !expirationHours.isEmpty()) {
				return Long.parseLong(expirationHours);
			}
		} catch (Exception e) {
			// 忽略异常，使用配置文件默认值
		}
		// 配置文件默认值：7 天
		return 24 * 7;
	}

	// 创建jwt
	public String createJWT(Map<String, Object> param) {
		String subject = JSON.toJSONString(param);
		long nowTime = System.currentTimeMillis();
		Date nowDate = new Date(nowTime);
		SecretKey key = generalKey();
		// 从数据库读取 Token 有效期（小时），转换为毫秒
		long expirationHours = getTokenExpirationHours();
		long expireTimeMillis = expirationHours * 60 * 60 * 1000;

		DefaultClaims defaultClaims = new DefaultClaims();
		defaultClaims.setIssuer(jwtProperties.getPayload().getRegisterdClaims().getIss());
		defaultClaims.setExpiration(new Date(System.currentTimeMillis() + expireTimeMillis));
		defaultClaims.setSubject(subject);
		defaultClaims.setAudience(jwtProperties.getPayload().getRegisterdClaims().getAud());

		JwtBuilder builder = Jwts.builder()
				.setClaims(defaultClaims)
				.setIssuedAt(nowDate)
				.signWith(SignatureAlgorithm.forName(jwtProperties.getHeader().getAlg()), key);

		return builder.compact();
	}

	// 解密jwt
	public Claims parseJWT(String jwt) throws Exception {
		SecretKey key = generalKey();
        return Jwts.parser()
                .setSigningKey(key)
                .parseClaimsJws(jwt).getBody();
	}


}