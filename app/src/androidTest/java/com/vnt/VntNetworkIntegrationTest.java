package com.vnt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.os.ParcelFileDescriptor;
import android.system.Os;
import android.system.OsConstants;
import android.system.StructPollfd;
import org.junit.Test;

public class VntNetworkIntegrationTest {
    @Test public void matchesCoreIpv6AndClosesTransferredFdAfterStop() throws Exception {
        assertTrue(VntManager.init());
        try {
            VntNetwork network = VntManager.createNetwork("""
                    {"network_code":"android-test","device_id":"android-test",
                     "device_name":"Android test","ip":"10.26.0.2/24","device_mode":"no"}
                    """);
            assertNotNull(network);
            NetworkResult registered = network.getNetwork();
            VntApi.NetworkInfo status = network.getApi().getNetwork();
            assertEquals("10.26.0.2", registered.getIp());
            assertEquals(96, registered.getVirtualIpv6PrefixLen());
            assertEquals("fd76:6e74::a1a:2", status.virtualIpv6());
            assertEquals(status.virtualIpv6(), VirtualIpv6.address(registered.getIp()));

            network.stop();
            ParcelFileDescriptor[] pipe = ParcelFileDescriptor.createPipe();
            try (ParcelFileDescriptor read = pipe[0]; ParcelFileDescriptor write = pipe[1]) {
                int fd = write.detachFd();
                assertThrows(Exception.class, () -> network.applyRuntimeChange(fd));
                StructPollfd poll = new StructPollfd();
                poll.fd = read.getFileDescriptor();
                poll.events = (short) OsConstants.POLLIN;
                assertEquals(1, Os.poll(new StructPollfd[]{poll}, 0));
                assertTrue((poll.revents & OsConstants.POLLHUP) != 0);
            }
        } finally {
            VntManager.destroy();
        }
    }
}
