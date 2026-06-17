package com.company.trackingagent.windows;

import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class WindowsWindowMonitor {

    public String getActiveWindowTitle() {

        char[] windowText = new char[1024];

        HWND hwnd = User32.INSTANCE.GetForegroundWindow();

        User32.INSTANCE.GetWindowText(
                hwnd,
                windowText,
                1024
        );

        return new String(windowText).trim();
    }
}