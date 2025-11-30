package org.leon.account.common;

import java.nio.ByteBuffer;
import java.security.SecureRandom;

public class UUIDv7Generator {

    private static final SecureRandom random = new SecureRandom();

    public static byte[] generateUuidV7Bytes() {
        // 1. 获取当前毫秒时间戳（48 bits）
        long timeMillis = System.currentTimeMillis();

        // 2. 分配 16 字节
        byte[] uuidBytes = new byte[16];

        // 写入 timestamp（48 bits = 6 字节）
        uuidBytes[0] = (byte) (timeMillis >> 40);
        uuidBytes[1] = (byte) (timeMillis >> 32);
        uuidBytes[2] = (byte) (timeMillis >> 24);
        uuidBytes[3] = (byte) (timeMillis >> 16);
        uuidBytes[4] = (byte) (timeMillis >> 8);
        uuidBytes[5] = (byte) (timeMillis);

        // 3. version（固定 0b0111 = 7）
        uuidBytes[6] = (byte) 0x70;  // 前 4 bits = 0111 (v7)

        // 4. 填充后 4 bits + randA（8 bits）= 12 bits 随机数
        uuidBytes[6] |= (byte) (random.nextInt(16)); // 后 4 bits
        uuidBytes[7] = (byte) random.nextInt(256);

        // 5. randB（62 bits）
        long randB = random.nextLong();

        // 写入 62 bits（其实写满 8 字节，然后修剪）
        ByteBuffer buf = ByteBuffer.allocate(8);
        buf.putLong(randB);
        byte[] randBytes = buf.array();

        // 只用 7.75字节 → UUID 后面 8 字节，但需要清掉前 2 bits（保持 62 bits）
        randBytes[0] &= 0x3F; // 清除最高 2 bit

        // 写入 uuidBytes[8..15]
        System.arraycopy(randBytes, 0, uuidBytes, 8, 8);

        return uuidBytes;
    }

    public static String bytesToHex(byte[] bytes) {
        // 转换成 hex 字符串
        StringBuilder sb = new StringBuilder(36);

        for (int i = 0; i < bytes.length; i++) {
            sb.append(String.format("%02x", bytes[i]));

            // 插入 UUID 标准格式的 '-'
            if (i == 3 || i == 5 || i == 7 || i == 9) {
                sb.append("-");
            }
        }

        return sb.toString();
    }

    public static byte[] uuidStringToBytes(String uuid) {
        if (uuid == null || uuid.length() != 36) {
            throw new IllegalArgumentException("UUID string must be 36 characters long");
        }

        // 去掉 '-'
        String hex = uuid.replace("-", "");

        byte[] bytes = new byte[16];

        for (int i = 0; i < 16; i++) {
            int index = i * 2;
            bytes[i] = (byte) Integer.parseInt(hex.substring(index, index + 2), 16);
        }

        return bytes;
    }

}

