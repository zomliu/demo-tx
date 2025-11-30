package org.leon.account.common;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

public class HmacUtils {

    private static final String ALGORITHM = "HmacSHA256";

    /**
     * 生成 HMAC-SHA256 签名（Base64 编码）
     *
     * @param data   要签名的数据
     * @param secret 共享密钥
     * @return Base64 编码的签名字符串
     */
    public static String sign(String data, String secret) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            SecretKeySpec secretKey = new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8),
                    ALGORITHM
            );
            mac.init(secretKey);
            byte[] hmacData = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hmacData);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate HMAC signature", e);
        }
    }

    /**
     * 验证 HMAC 签名（防时序攻击）
     */
    public static boolean verify(String data, String secret, String expectedSignature) {
        String actualSignature = sign(data, secret);
        // 使用恒定时间比较防止时序攻击
        return MessageDigest.isEqual(
                actualSignature.getBytes(StandardCharsets.UTF_8),
                expectedSignature.getBytes(StandardCharsets.UTF_8)
        );
    }
}
