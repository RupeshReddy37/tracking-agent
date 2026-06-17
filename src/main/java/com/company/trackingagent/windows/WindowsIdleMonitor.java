package com.company.trackingagent.windows;

import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.User32; 
import com.sun.jna.platform.win32.WinUser; 


@Slf4j
@Component
public class WindowsIdleMonitor {

    public long getIdleSeconds() {

        WinUser.LASTINPUTINFO lastInputInfo = new WinUser.LASTINPUTINFO();

        lastInputInfo.cbSize = lastInputInfo.size();

        User32.INSTANCE.GetLastInputInfo(lastInputInfo);

        long idleMillis =
                Kernel32.INSTANCE.GetTickCount64()
                        - lastInputInfo.dwTime;

        log.info("Reading windows idle time");

        return idleMillis / 1000;
    }
}
