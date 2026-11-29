package com.vnt;

/** Address mapping shared with vnt_core::virtual_ipv6. */
public final class VirtualIpv6 {
    public static final String NETWORK = "fd76:6e74::";

    private VirtualIpv6() { }

    public static String address(String ipv4) {
        String[] parts = ipv4.split("\\.");
        if (parts.length != 4) throw new IllegalArgumentException("无效的虚拟 IPv4：" + ipv4);
        int host = 0;
        for (String part : parts) {
            int octet = Integer.parseInt(part);
            if (octet < 0 || octet > 255) {
                throw new IllegalArgumentException("无效的虚拟 IPv4：" + ipv4);
            }
            host = (host << 8) | octet;
        }
        return NETWORK + Integer.toHexString(host >>> 16) + ":" + Integer.toHexString(host & 0xffff);
    }
}
